package pe.unsa.autotaller.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.unsa.autotaller.dto.RepuestoRequest;
import pe.unsa.autotaller.dto.RepuestoResponse;
import pe.unsa.autotaller.dao.RepuestoRepository;
import pe.unsa.autotaller.exception.ConflictException;
import pe.unsa.autotaller.exception.ResourceNotFoundException;
import pe.unsa.autotaller.model.Repuesto;

@Service
@Transactional(readOnly = true)
public class RepuestoService {

    private final RepuestoRepository repository;

    public RepuestoService(RepuestoRepository repository) {
        this.repository = repository;
    }

    public Page<RepuestoResponse> listar(String buscar, String categoria, boolean stockBajo, Pageable pageable) {
        validarPaginacion(pageable);
        String filtro = limpiar(buscar);
        String filtroCategoria = limpiar(categoria);
        return repository.buscarActivos(filtro, filtroCategoria, stockBajo, pageable).map(this::toResponse);
    }

    public RepuestoResponse obtener(Long id) {
        return toResponse(buscarActivo(id));
    }

    @Transactional
    public RepuestoResponse crear(RepuestoRequest request) {
        if (repository.existsByCodigoIgnoreCase(request.codigo().trim())) {
            throw new ConflictException("El código del repuesto ya está registrado");
        }
        Repuesto repuesto = new Repuesto();
        aplicar(repuesto, request);
        return toResponse(repository.save(repuesto));
    }

    @Transactional
    public RepuestoResponse actualizar(Long id, RepuestoRequest request) {
        Repuesto repuesto = buscarActivo(id);
        if (repository.existsByCodigoIgnoreCaseAndIdNot(request.codigo().trim(), id)) {
            throw new ConflictException("El código del repuesto ya está registrado");
        }
        aplicar(repuesto, request);
        return toResponse(repository.save(repuesto));
    }

    @Transactional
    public void desactivar(Long id) {
        Repuesto repuesto = buscarActivo(id);
        repuesto.setActivo(false);
    }

    private Repuesto buscarActivo(Long id) {
        return repository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Repuesto no encontrado: " + id));
    }

    private void aplicar(Repuesto entity, RepuestoRequest request) {
        entity.setCodigo(request.codigo().trim());
        entity.setNombre(request.nombre().trim());
        entity.setCategoria(limpiar(request.categoria()));
        entity.setStock(request.stock());
        entity.setStockMinimo(request.stockMinimo());
        entity.setPrecioVenta(request.precioVenta());
    }

    private RepuestoResponse toResponse(Repuesto r) {
        return new RepuestoResponse(r.getId(), r.getCodigo(), r.getNombre(), r.getCategoria(),
                r.getStock(), r.getStockMinimo(), r.getPrecioVenta(), r.isActivo());
    }

    private String limpiar(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private void validarPaginacion(Pageable pageable) {
        if (pageable.getPageNumber() < 0 || pageable.getPageSize() < 1 || pageable.getPageSize() > 100) {
            throw new IllegalArgumentException("Parámetros de paginación inválidos");
        }
    }
}
