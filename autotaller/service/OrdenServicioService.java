package pe.unsa.autotaller.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.unsa.autotaller.dao.*;
import pe.unsa.autotaller.dto.*;
import pe.unsa.autotaller.exception.ConflictException;
import pe.unsa.autotaller.exception.ResourceNotFoundException;
import pe.unsa.autotaller.model.*;
import pe.unsa.autotaller.security.UsuarioPrincipal;

@Service
@Transactional(readOnly = true)
public class OrdenServicioService {

    private final OrdenServicioRepository ordenes;
    private final VehiculoRepository vehiculos;
    private final UsuarioRepository usuarios;
    private final ServicioRepository servicios;
    private final RepuestoRepository repuestos;
    private final DetalleServicioOrdenRepository detalleServicios;
    private final DetalleRepuestoOrdenRepository detalleRepuestos;
    private final HistorialOrdenRepository historiales;
    private final CotizacionRepository cotizaciones;
    private final PagoRepository pagos;

    public OrdenServicioService(OrdenServicioRepository ordenes, VehiculoRepository vehiculos,
                                UsuarioRepository usuarios, ServicioRepository servicios,
                                RepuestoRepository repuestos, DetalleServicioOrdenRepository detalleServicios,
                                DetalleRepuestoOrdenRepository detalleRepuestos,
                                HistorialOrdenRepository historiales, CotizacionRepository cotizaciones,
                                PagoRepository pagos) {
        this.ordenes = ordenes;
        this.vehiculos = vehiculos;
        this.usuarios = usuarios;
        this.servicios = servicios;
        this.repuestos = repuestos;
        this.detalleServicios = detalleServicios;
        this.detalleRepuestos = detalleRepuestos;
        this.historiales = historiales;
        this.cotizaciones = cotizaciones;
        this.pagos = pagos;
    }

    public Page<OrdenListResponse> listar(String buscar, EstadoOrden estado, Long mecanicoId,
                                          LocalDate desde, LocalDate hasta, Pageable pageable,
                                          UsuarioPrincipal principal) {
        validarRango(desde, hasta);
        validarPaginacion(pageable);
        Long filtroMecanico = "Mecánico".equals(principal.rol()) ? principal.id() : mecanicoId;
        Page<OrdenServicio> pagina = ordenes.buscar(limpiar(buscar), estado, filtroMecanico,
                inicio(desde), fin(hasta), pageable);
        return pagina.map(this::toListResponse);
    }

    public OrdenResponse obtener(Long id, UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(id);
        verificarMecanicoPropietario(orden, principal);
        return toResponse(orden);
    }

    @Transactional
    public OrdenResponse crear(OrdenCreateRequest request, UsuarioPrincipal principal) {
        if (request.servicios() == null || request.servicios().isEmpty()) {
            throw new IllegalArgumentException("La orden debe incluir al menos un servicio");
        }
        Vehiculo vehiculo = vehiculos.findById(request.vehiculoId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo no encontrado: " + request.vehiculoId()));
        Usuario mecanico = buscarMecanico(request.mecanicoId());
        ordenes.findTopByVehiculo_IdOrderByFechaIngresoDesc(vehiculo.getId()).ifPresent(ultima -> {
            if (request.kilometraje() < ultima.getKilometraje()) {
                throw new ConflictException("El kilometraje no puede ser menor al registrado anteriormente");
            }
        });

        OrdenServicio orden = new OrdenServicio();
        orden.setVehiculo(vehiculo);
        orden.setMecanico(mecanico);
        orden.setKilometraje(request.kilometraje());
        orden.setFallaReportada(request.fallaReportada().trim());
        orden.setPrioridad(request.prioridad());
        orden.setFechaIngreso(LocalDateTime.now());
        orden.setFechaEntregaEstimada(request.fechaEntregaEst());
        orden.setEstado(EstadoOrden.RECIBIDO);
        orden = ordenes.save(orden);
        orden.setNumero("ORD-" + String.format("%08d", orden.getId()));

        for (ServicioItemRequest item : request.servicios()) {
            Servicio servicio = servicios.findByIdAndActivoTrue(item.servicioId())
                    .orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado: " + item.servicioId()));
            DetalleServicioOrden detalle = new DetalleServicioOrden();
            detalle.setOrden(orden);
            detalle.setServicio(servicio);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(servicio.getPrecioBase());
            detalleServicios.save(detalle);
        }
        if (request.repuestos() != null) {
            for (RepuestoItemRequest item : request.repuestos()) {
                agregarRepuesto(orden, item.repuestoId(), item.cantidad());
            }
        }
        recalcularTotal(orden);
        guardarHistorial(orden, principal, null);
        return toResponse(orden);
    }

    @Transactional
    public OrdenResponse actualizar(Long id, OrdenUpdateRequest request, UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(id);
        verificarMecanicoPropietario(orden, principal);
        asegurarEditable(orden);
        orden.setFallaReportada(request.fallaReportada().trim());
        orden.setPrioridad(request.prioridad());
        orden.setMecanico(buscarMecanico(request.mecanicoId()));
        orden.setFechaEntregaEstimada(request.fechaEntregaEst());
        return toResponse(ordenes.save(orden));
    }

    @Transactional
    public OrdenResponse cambiarEstado(Long id, EstadoOrden destino, String comentario,
                                       UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(id);
        verificarMecanicoPropietario(orden, principal);
        EstadoOrden actual = orden.getEstado();
        boolean permitido = switch (actual) {
            case RECIBIDO -> destino == EstadoOrden.DIAGNOSTICO;
            case APROBADO -> destino == EstadoOrden.REPARACION;
            case REPARACION -> destino == EstadoOrden.LISTO;
            case LISTO -> destino == EstadoOrden.ENTREGADO;
            default -> false;
        };
        if (!permitido) {
            throw new ConflictException("Transición de estado no permitida: " + actual + " -> " + destino);
        }
        if (destino == EstadoOrden.REPARACION) {
            Cotizacion aprobada = cotizaciones.findTopByOrden_IdAndEstadoOrderByCreadaEnDesc(
                    id, EstadoCotizacion.APROBADA)
                    .orElseThrow(() -> new ConflictException("Se requiere una cotización aprobada"));
            if (orden.getTotal().compareTo(aprobada.getMonto().multiply(new BigDecimal("1.10"))) > 0) {
                throw new ConflictException("El costo supera en más de 10% lo aprobado; se requiere una nueva cotización");
            }
        }
        if (destino == EstadoOrden.ENTREGADO) {
            BigDecimal saldo = saldo(orden);
            if (saldo.signum() > 0 && !"Administrador".equals(principal.rol())) {
                throw new ConflictException("No se puede entregar una orden con saldo pendiente");
            }
            orden.setFechaEntrega(LocalDateTime.now());
        }
        orden.setEstado(destino);
        ordenes.save(orden);
        guardarHistorial(orden, principal, comentario);
        return toResponse(orden);
    }

    @Transactional
    public OrdenResponse diagnostico(Long id, DiagnosticoRequest request, UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(id);
        verificarMecanicoPropietario(orden, principal);
        orden.setDiagnostico(request.diagnostico().trim());
        orden.setTrabajosRealizados(request.trabajosRealizados().trim());
        return toResponse(ordenes.save(orden));
    }

    @Transactional
    public AgregarRepuestoResponse agregarRepuesto(Long id, AgregarRepuestoRequest request,
                                                    UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(id);
        verificarMecanicoPropietario(orden, principal);
        asegurarEditable(orden);
        DetalleRepuestoOrden detalle = agregarRepuesto(orden, request.repuestoId(), request.cantidad());
        recalcularTotal(orden);
        ordenes.save(orden);
        return new AgregarRepuestoResponse(detalleRepuestoResponse(detalle), orden.getTotal());
    }

    @Transactional
    public void quitarRepuesto(Long id, Long detalleId, UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(id);
        verificarMecanicoPropietario(orden, principal);
        asegurarEditable(orden);
        DetalleRepuestoOrden detalle = detalleRepuestos.findByIdAndOrden_Id(detalleId, id)
                .orElseThrow(() -> new ResourceNotFoundException("Detalle de repuesto no encontrado: " + detalleId));
        Repuesto repuesto = repuestos.findByIdForUpdate(detalle.getRepuesto().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Repuesto no encontrado"));
        repuesto.setStock(Math.addExact(repuesto.getStock(), detalle.getCantidad()));
        detalleRepuestos.delete(detalle);
        recalcularTotal(orden);
        ordenes.save(orden);
    }

    public List<HistorialOrdenResponse> historial(Long id, UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(id);
        verificarMecanicoPropietario(orden, principal);
        return historiales.findByOrden_IdOrderByFechaAsc(id).stream()
                .map(h -> new HistorialOrdenResponse(h.getFecha(), h.getEstado(),
                        h.getUsuario() == null ? null : h.getUsuario().getNombre(), h.getComentario()))
                .toList();
    }

    @Transactional
    public OrdenResponse anular(Long id, String comentario, UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(id);
        if (orden.getEstado() == EstadoOrden.ENTREGADO) {
            throw new ConflictException("No se puede anular una orden entregada");
        }
        if (orden.getEstado() == EstadoOrden.CANCELADO) {
            throw new ConflictException("La orden ya está anulada");
        }
        for (DetalleRepuestoOrden detalle : detalleRepuestos.findByOrden_IdOrderById(id)) {
            Repuesto repuesto = repuestos.findByIdForUpdate(detalle.getRepuesto().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Repuesto no encontrado"));
            repuesto.setStock(Math.addExact(repuesto.getStock(), detalle.getCantidad()));
        }
        orden.setEstado(EstadoOrden.CANCELADO);
        ordenes.save(orden);
        guardarHistorial(orden, principal, comentario);
        return toResponse(orden);
    }

    public List<CotizacionResponse> cotizaciones(Long ordenId, UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(ordenId);
        verificarMecanicoPropietario(orden, principal);
        return cotizaciones.findByOrden_IdOrderByCreadaEnDesc(ordenId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public CotizacionResponse crearCotizacion(Long ordenId, BigDecimal monto, UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(ordenId);
        if (orden.getEstado() == EstadoOrden.ENTREGADO || orden.getEstado() == EstadoOrden.CANCELADO) {
            throw new ConflictException("No se puede cotizar una orden cerrada");
        }
        if (cotizaciones.existsByOrden_IdAndEstado(ordenId, EstadoCotizacion.PENDIENTE)) {
            throw new ConflictException("La orden ya tiene una cotización pendiente");
        }
        Cotizacion cotizacion = new Cotizacion();
        cotizacion.setOrden(orden);
        cotizacion.setMonto(monto);
        Cotizacion guardada = cotizaciones.save(cotizacion);
        orden.setEstado(EstadoOrden.COTIZADO);
        ordenes.save(orden);
        guardarHistorial(orden, principal, "Cotización creada");
        return toResponse(guardada);
    }

    @Transactional
    public CotizacionResponse actualizarCotizacion(Long id, EstadoCotizacion estado,
                                                    UsuarioPrincipal principal) {
        if (estado == EstadoCotizacion.PENDIENTE) {
            throw new IllegalArgumentException("El estado debe ser APROBADA o RECHAZADA");
        }
        Cotizacion cotizacion = cotizaciones.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cotización no encontrada: " + id));
        if (cotizacion.getEstado() != EstadoCotizacion.PENDIENTE) {
            throw new ConflictException("Solo se pueden resolver cotizaciones pendientes");
        }
        OrdenServicio orden = cotizacion.getOrden();
        cotizacion.setEstado(estado);
        cotizacion.setActualizadaEn(LocalDateTime.now());
        if (estado == EstadoCotizacion.APROBADA) {
            orden.setEstado(EstadoOrden.APROBADO);
        } else {
            orden.setEstado(EstadoOrden.DIAGNOSTICO);
        }
        ordenes.save(orden);
        guardarHistorial(orden, principal, "Cotización " + estado);
        return toResponse(cotizaciones.save(cotizacion));
    }

    public PagosResumenResponse listarPagos(Long ordenId, UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(ordenId);
        verificarMecanicoPropietario(orden, principal);
        List<PagoResponse> items = pagos.findByOrden_IdOrderByFechaPagoAsc(ordenId).stream()
                .map(this::toResponse).toList();
        return new PagosResumenResponse(items, orden.getTotal(), pagado(orden), saldo(orden));
    }

    @Transactional
    public PagosResumenResponse registrarPago(Long ordenId, PagoCreateRequest request,
                                              UsuarioPrincipal principal) {
        OrdenServicio orden = buscar(ordenId);
        if (orden.getEstado() == EstadoOrden.CANCELADO) {
            throw new ConflictException("No se puede registrar un pago para una orden anulada");
        }
        if (request.monto().compareTo(saldo(orden)) > 0) {
            throw new ConflictException("El pago no puede ser mayor al saldo pendiente");
        }
        Pago pago = new Pago();
        pago.setOrden(orden);
        pago.setMonto(request.monto());
        pago.setMedioPago(request.medioPago().trim());
        pago.setReferencia(limpiar(request.referencia()));
        pagos.save(pago);
        return listarPagos(ordenId, principal);
    }

    public OrdenServicio buscar(Long id) {
        return ordenes.obtenerConRelaciones(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + id));
    }

    public BigDecimal pagado(OrdenServicio orden) {
        BigDecimal value = pagos.totalPagado(orden.getId());
        return value == null ? BigDecimal.ZERO : value;
    }

    public BigDecimal saldo(OrdenServicio orden) {
        return orden.getTotal().subtract(pagado(orden)).max(BigDecimal.ZERO);
    }

    private DetalleRepuestoOrden agregarRepuesto(OrdenServicio orden, Long repuestoId, Integer cantidad) {
        Repuesto repuesto = repuestos.findActivoByIdForUpdate(repuestoId)
                .orElseThrow(() -> new ResourceNotFoundException("Repuesto no encontrado: " + repuestoId));
        if (repuesto.getStock() < cantidad) {
            throw new ConflictException("Stock insuficiente para el repuesto " + repuesto.getCodigo());
        }
        repuesto.setStock(repuesto.getStock() - cantidad);
        DetalleRepuestoOrden detalle = new DetalleRepuestoOrden();
        detalle.setOrden(orden);
        detalle.setRepuesto(repuesto);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(repuesto.getPrecioVenta());
        return detalleRepuestos.save(detalle);
    }

    private void recalcularTotal(OrdenServicio orden) {
        BigDecimal totalServicios = detalleServicios.findByOrden_IdOrderById(orden.getId()).stream()
                .map(d -> d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalRepuestos = detalleRepuestos.findByOrden_IdOrderById(orden.getId()).stream()
                .map(d -> d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        orden.setTotal(totalServicios.add(totalRepuestos));
    }

    private Usuario buscarMecanico(Long id) {
        Usuario usuario = usuarios.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mecánico no encontrado: " + id));
        if (!usuario.isActivo() || !"Mecánico".equals(usuario.getRol().getNombre())) {
            throw new IllegalArgumentException("El usuario asignado debe ser un mecánico activo");
        }
        return usuario;
    }

    private void guardarHistorial(OrdenServicio orden, UsuarioPrincipal principal, String comentario) {
        HistorialOrden historial = new HistorialOrden();
        historial.setOrden(orden);
        historial.setEstado(orden.getEstado().name());
        historial.setUsuario(usuarios.findById(principal.id()).orElse(null));
        historial.setComentario(limpiar(comentario));
        historiales.save(historial);
    }

    private void asegurarEditable(OrdenServicio orden) {
        if (orden.getEstado() == EstadoOrden.ENTREGADO || orden.getEstado() == EstadoOrden.CANCELADO) {
            throw new ConflictException("La orden ya está cerrada y no puede modificarse");
        }
    }

    private void verificarMecanicoPropietario(OrdenServicio orden, UsuarioPrincipal principal) {
        if ("Mecánico".equals(principal.rol()) && !orden.getMecanico().getId().equals(principal.id())) {
            throw new AccessDeniedException("El mecánico solo puede consultar o modificar sus órdenes");
        }
    }

    private OrdenResponse toResponse(OrdenServicio orden) {
        List<DetalleServicioResponse> ds = detalleServicios.findByOrden_IdOrderById(orden.getId()).stream()
                .map(d -> new DetalleServicioResponse(d.getId(), d.getServicio().getId(), d.getServicio().getNombre(),
                        d.getCantidad(), d.getPrecioUnitario(),
                        d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad())))).toList();
        List<DetalleRepuestoResponse> dr = detalleRepuestos.findByOrden_IdOrderById(orden.getId()).stream()
                .map(this::detalleRepuestoResponse).toList();
        return new OrdenResponse(orden.getId(), orden.getNumero(), orden.getVehiculo().getCliente().getId(),
                orden.getVehiculo().getCliente().getNombres(), orden.getVehiculo().getId(), orden.getVehiculo().getPlaca(),
                orden.getMecanico().getId(), orden.getMecanico().getNombre(), orden.getKilometraje(),
                orden.getFallaReportada(), orden.getDiagnostico(), orden.getTrabajosRealizados(),
                orden.getPrioridad(), orden.getEstado(), orden.getFechaIngreso(), orden.getFechaEntregaEstimada(),
                orden.getTotal(), pagado(orden), saldo(orden), ds, dr);
    }

    private DetalleRepuestoResponse detalleRepuestoResponse(DetalleRepuestoOrden d) {
        return new DetalleRepuestoResponse(d.getId(), d.getRepuesto().getId(), d.getRepuesto().getCodigo(),
                d.getRepuesto().getNombre(), d.getCantidad(), d.getPrecioUnitario(),
                d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad())));
    }

    private OrdenListResponse toListResponse(OrdenServicio o) {
        return new OrdenListResponse(o.getId(), o.getNumero(), o.getVehiculo().getCliente().getNombres(),
                o.getVehiculo().getPlaca(), o.getMecanico().getNombre(), o.getEstado(),
                o.getFechaIngreso(), o.getTotal());
    }

    private CotizacionResponse toResponse(Cotizacion c) {
        return new CotizacionResponse(c.getId(), c.getMonto(), c.getEstado(), c.getCreadaEn(), c.getActualizadaEn());
    }

    private PagoResponse toResponse(Pago p) {
        return new PagoResponse(p.getId(), p.getMonto(), p.getMedioPago(), p.getReferencia(), p.getFechaPago());
    }

    private LocalDateTime inicio(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    private LocalDateTime fin(LocalDate date) {
        return date == null ? null : date.plusDays(1).atStartOfDay().minusNanos(1);
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a hasta");
        }
    }

    private void validarPaginacion(Pageable pageable) {
        if (pageable.getPageNumber() < 0 || pageable.getPageSize() < 1 || pageable.getPageSize() > 100) {
            throw new IllegalArgumentException("Parámetros de paginación inválidos");
        }
    }

    private String limpiar(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
