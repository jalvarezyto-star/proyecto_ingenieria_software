package pe.unsa.autotaller.controller;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import pe.unsa.autotaller.dto.VehiculoRequest;
import pe.unsa.autotaller.dto.VehiculoResponse;
import pe.unsa.autotaller.service.VehiculoService;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {

    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    // GET ?placa=&page=0&size=10 -> 200
    @GetMapping
    public Page<VehiculoResponse> listar(

            @RequestParam(required = false)
            String placa,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Parámetros de paginación inválidos");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").ascending());

        return vehiculoService.listar(
                placa,
                pageable);
    }

    // GET /{id} -> 200 | 404
    @GetMapping("/{id}")
    public VehiculoResponse obtener(@PathVariable Long id) {

        return vehiculoService.obtener(id);
    }

    // POST -> 201 | 400 | 409
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculoResponse crear(@Valid @RequestBody VehiculoRequest request) {
        return vehiculoService.crear(request);
    }

    // PUT /{id} -> 200 | 400 | 404 | 409
    @PutMapping("/{id}")
    public VehiculoResponse actualizar(@PathVariable Long id, @Valid @RequestBody VehiculoRequest request) {
        return vehiculoService.actualizar(id, request);
    }

    // DELETE /{id} -> 204 | 404 | 409 si tiene órdenes
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        vehiculoService.eliminar(id);
    }
}
