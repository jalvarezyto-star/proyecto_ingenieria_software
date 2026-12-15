package pe.unsa.autotaller.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import pe.unsa.autotaller.dto.RepuestoRequest;
import pe.unsa.autotaller.dto.RepuestoResponse;
import pe.unsa.autotaller.service.RepuestoService;

@RestController
@RequestMapping("/api/repuestos")
public class RepuestoController {

    private final RepuestoService repuestoService;

    public RepuestoController(RepuestoService repuestoService) {
        this.repuestoService = repuestoService;
    }

    // GET ?buscar=&categoria=&stockBajo=false&page=0&size=10 -> 200
    @GetMapping
    public Page<RepuestoResponse> listar(@RequestParam(required = false) String buscar,
                                         @RequestParam(required = false) String categoria,
                                         @RequestParam(defaultValue = "false") boolean stockBajo,
                                         Pageable pageable) {
        return repuestoService.listar(buscar, categoria, stockBajo, pageable);
    }

    // GET /{id} -> 200 | 404
    @GetMapping("/{id}")
    public RepuestoResponse obtener(@PathVariable Long id) {
        return repuestoService.obtener(id);
    }

    // POST -> 201 | 400 | 409
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_Administrador')")
    @ResponseStatus(HttpStatus.CREATED)
    public RepuestoResponse crear(@Valid @RequestBody RepuestoRequest request) {
        return repuestoService.crear(request);
    }

    // PUT /{id} -> 200 | 400 | 404 | 409
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_Administrador')")
    public RepuestoResponse actualizar(@PathVariable Long id, @Valid @RequestBody RepuestoRequest request) {
        return repuestoService.actualizar(id, request);
    }

    // DELETE /{id} -> 204 | 404 (no se borra, queda inactivo)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_Administrador')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Long id) {
        repuestoService.desactivar(id);
    }
}
