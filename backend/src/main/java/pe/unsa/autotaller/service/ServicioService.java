package pe.unsa.autotaller.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.unsa.autotaller.dao.ServicioRepository;
import pe.unsa.autotaller.dto.ServicioRequest;
import pe.unsa.autotaller.dto.ServicioResponse;
import pe.unsa.autotaller.exception.ConflictException;
import pe.unsa.autotaller.exception.ResourceNotFoundException;
import pe.unsa.autotaller.model.Servicio;

@Service
@Transactional(readOnly = true)
public class ServicioService {

    private final ServicioRepository repository;

    public ServicioService(ServicioRepository repository) {
        this.repository = repository;
    }

    public List<ServicioResponse> listar(String buscar) {
        List<Servicio> encontrados = buscar == null || buscar.isBlank()
                ? repository.findByActivoTrueOrderByNombreAsc()
                : repository.findByActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(buscar.trim());
        return encontrados.stream().map(this::toResponse).toList();
    }

    @Transactional
    public ServicioResponse crear(ServicioRequest request) {
        if (repository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new ConflictException("El nombre del servicio ya está registrado");
        }
        Servicio servicio = new Servicio();
        aplicar(servicio, request);
        return toResponse(repository.save(servicio));
    }

    @Transactional
    public ServicioResponse actualizar(Integer id, ServicioRequest request) {
        Servicio servicio = buscarActivo(id);
        if (repository.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id)) {
            throw new ConflictException("El nombre del servicio ya está registrado");
        }
        aplicar(servicio, request);
        return toResponse(repository.save(servicio));
    }

    @Transactional
    public void desactivar(Integer id) {
        buscarActivo(id).setActivo(false);
    }

    private Servicio buscarActivo(Integer id) {
        return repository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado: " + id));
    }

    private void aplicar(Servicio entity, ServicioRequest request) {
        entity.setNombre(request.nombre().trim());
        entity.setDescripcion(request.descripcion() == null || request.descripcion().isBlank()
                ? null : request.descripcion().trim());
        entity.setPrecioBase(request.precioBase());
    }

    private ServicioResponse toResponse(Servicio s) {
        return new ServicioResponse(s.getId(), s.getNombre(), s.getDescripcion(), s.getPrecioBase(), s.isActivo());
    }
}
