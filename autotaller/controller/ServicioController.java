package pe.unsa.autotaller.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import pe.unsa.autotaller.dto.ServicioRequest;
import pe.unsa.autotaller.dto.ServicioResponse;
import pe.unsa.autotaller.service.ServicioService;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    private final ServicioService servicioService;

    public ServicioController(ServicioService servicioService) {
        this.servicioService = servicioService;
    }

    // GET ?buscar= -> 200 (solo activos)
    @GetMapping
    public List<ServicioResponse> listar(@RequestParam(required = false) String buscar) {
        return servicioService.listar(buscar);
    }

    // POST -> 201 | 400 | 409
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_Administrador')")
    @ResponseStatus(HttpStatus.CREATED)
    public ServicioResponse crear(@Valid @RequestBody ServicioRequest request) {
        return servicioService.crear(request);
    }

    // PUT /{id} -> 200 | 400 | 404 | 409
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_Administrador')")
    public ServicioResponse actualizar(@PathVariable Integer id, @Valid @RequestBody ServicioRequest request) {
        return servicioService.actualizar(id, request);
    }

    // DELETE /{id} -> 204 | 404 (no se borra, queda inactivo)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_Administrador')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Integer id) {
        servicioService.desactivar(id);
    }
}
