package pe.unsa.autotaller.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.unsa.autotaller.dao.DetalleServicioOrdenRepository;
import pe.unsa.autotaller.dao.OrdenServicioRepository;
import pe.unsa.autotaller.dao.PagoRepository;
import pe.unsa.autotaller.dao.RepuestoRepository;
import pe.unsa.autotaller.dto.*;
import pe.unsa.autotaller.model.EstadoOrden;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final OrdenServicioRepository ordenes;
    private final PagoRepository pagos;
    private final RepuestoRepository repuestos;
    private final DetalleServicioOrdenRepository detalleServicios;

    public DashboardService(OrdenServicioRepository ordenes, PagoRepository pagos,
                           RepuestoRepository repuestos, DetalleServicioOrdenRepository detalleServicios) {
        this.ordenes = ordenes;
        this.pagos = pagos;
        this.repuestos = repuestos;
        this.detalleServicios = detalleServicios;
    }

    public DashboardResumenResponse resumen(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.plusDays(1).atStartOfDay().minusNanos(1);
        List<pe.unsa.autotaller.model.OrdenServicio> ordenesPeriodo = ordenes.findByFechaIngresoBetween(inicio, fin);
        BigDecimal cobrado = pagos.findByFechaPagoBetween(inicio, fin).stream()
                .map(pe.unsa.autotaller.model.Pago::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
        long enProceso = ordenesPeriodo.stream()
                .filter(o -> List.of(EstadoOrden.RECIBIDO, EstadoOrden.DIAGNOSTICO, EstadoOrden.COTIZADO,
                        EstadoOrden.APROBADO, EstadoOrden.REPARACION, EstadoOrden.LISTO).contains(o.getEstado()))
                .count();
        return new DashboardResumenResponse(ordenesPeriodo.size(), cobrado, enProceso,
                repuestos.contarStockBajo());
    }

    public List<DashboardMesResponse> ingresosPorMes(int anio) {
        validarAnio(anio);
        LocalDateTime inicio = LocalDate.of(anio, 1, 1).atStartOfDay();
        LocalDateTime fin = LocalDate.of(anio + 1, 1, 1).atStartOfDay().minusNanos(1);
        Map<Integer, BigDecimal> porMes = new java.util.TreeMap<>();
        for (var pago : pagos.findByFechaPagoBetween(inicio, fin)) {
            porMes.merge(pago.getFechaPago().getMonthValue(), pago.getMonto(), BigDecimal::add);
        }
        List<DashboardMesResponse> resultado = new ArrayList<>();
        for (int mes = 1; mes <= 12; mes++) {
            resultado.add(new DashboardMesResponse(mes, porMes.getOrDefault(mes, BigDecimal.ZERO)));
        }
        return resultado;
    }

    public List<DashboardEstadoResponse> ordenesPorEstado(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        Map<EstadoOrden, Long> conteo = new EnumMap<>(EstadoOrden.class);
        for (var orden : ordenes.findByFechaIngresoBetween(desde.atStartOfDay(),
                hasta.plusDays(1).atStartOfDay().minusNanos(1))) {
            conteo.merge(orden.getEstado(), 1L, Long::sum);
        }
        return java.util.Arrays.stream(EstadoOrden.values())
                .map(estado -> new DashboardEstadoResponse(estado, conteo.getOrDefault(estado, 0L))).toList();
    }

    public List<DashboardServicioResponse> serviciosTop(LocalDate desde, LocalDate hasta, int limite) {
        validarRango(desde, hasta);
        if (limite < 1 || limite > 20) {
            throw new IllegalArgumentException("El límite debe estar entre 1 y 20");
        }
        return detalleServicios.topServicios(desde.atStartOfDay(),
                        hasta.plusDays(1).atStartOfDay().minusNanos(1), PageRequest.of(0, limite))
                .stream().map(row -> new DashboardServicioResponse((String) row[0], ((Number) row[1]).longValue()))
                .toList();
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Las fechas desde y hasta son obligatorias");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a hasta");
        }
    }

    private void validarAnio(int anio) {
        if (anio < 1900 || anio > LocalDate.now().getYear() + 1) {
            throw new IllegalArgumentException("El año no es válido");
        }
    }
}
