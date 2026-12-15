package pe.unsa.autotaller.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import pe.unsa.autotaller.dto.*;
import pe.unsa.autotaller.model.EstadoOrden;
import pe.unsa.autotaller.security.UsuarioPrincipal;
import pe.unsa.autotaller.service.OrdenServicioService;

@RestController
@RequestMapping("/api")
public class OrdenServicioController {

    private final OrdenServicioService service;

    public OrdenServicioController(OrdenServicioService service) {
        this.service = service;
    }

    @GetMapping("/ordenes")
    public Page<OrdenListResponse> listar(@RequestParam(required = false) String buscar,
                                          @RequestParam(required = false) EstadoOrden estado,
                                          @RequestParam(required = false) Long mecanicoId,
                                          @RequestParam(required = false) LocalDate desde,
                                          @RequestParam(required = false) LocalDate hasta,
                                          Pageable pageable,
                                          @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.listar(buscar, estado, mecanicoId, desde, hasta, pageable, principal);
    }

    @GetMapping("/ordenes/{id}")
    public OrdenResponse obtener(@PathVariable Long id,
                                 @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.obtener(id, principal);
    }

    @PostMapping("/ordenes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ROLE_Administrador','ROLE_Recepcionista')")
    public OrdenResponse crear(@Valid @RequestBody OrdenCreateRequest request,
                               @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.crear(request, principal);
    }

    @PutMapping("/ordenes/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_Administrador','ROLE_Recepcionista')")
    public OrdenResponse actualizar(@PathVariable Long id, @Valid @RequestBody OrdenUpdateRequest request,
                                    @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.actualizar(id, request, principal);
    }

    @PatchMapping("/ordenes/{id}/estado")
    public OrdenResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoOrdenRequest request,
                                       @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.cambiarEstado(id, request.estado(), request.comentario(), principal);
    }

    @PatchMapping("/ordenes/{id}/diagnostico")
    @PreAuthorize("hasAnyAuthority('ROLE_Administrador','ROLE_Mecánico')")
    public OrdenResponse diagnostico(@PathVariable Long id, @Valid @RequestBody DiagnosticoRequest request,
                                     @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.diagnostico(id, request, principal);
    }

    @PostMapping("/ordenes/{id}/repuestos")
    @ResponseStatus(HttpStatus.CREATED)
    public AgregarRepuestoResponse agregarRepuesto(@PathVariable Long id,
                                                    @Valid @RequestBody AgregarRepuestoRequest request,
                                                    @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.agregarRepuesto(id, request, principal);
    }

    @DeleteMapping("/ordenes/{id}/repuestos/{detalleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarRepuesto(@PathVariable Long id, @PathVariable Long detalleId,
                               @AuthenticationPrincipal UsuarioPrincipal principal) {
        service.quitarRepuesto(id, detalleId, principal);
    }

    @GetMapping("/ordenes/{id}/historial")
    public List<HistorialOrdenResponse> historial(@PathVariable Long id,
                                                  @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.historial(id, principal);
    }

    @PatchMapping("/ordenes/{id}/anular")
    @PreAuthorize("hasAuthority('ROLE_Administrador')")
    public OrdenResponse anular(@PathVariable Long id, @Valid @RequestBody AnularOrdenRequest request,
                                @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.anular(id, request.comentario(), principal);
    }

    @GetMapping("/ordenes/{id}/cotizaciones")
    public List<CotizacionResponse> cotizaciones(@PathVariable Long id,
                                                  @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.cotizaciones(id, principal);
    }

    @PostMapping("/ordenes/{id}/cotizaciones")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ROLE_Administrador','ROLE_Recepcionista')")
    public CotizacionResponse crearCotizacion(@PathVariable Long id,
                                               @Valid @RequestBody CotizacionCreateRequest request,
                                               @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.crearCotizacion(id, request.monto(), principal);
    }

    @PatchMapping("/cotizaciones/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_Administrador','ROLE_Recepcionista')")
    public CotizacionResponse actualizarCotizacion(@PathVariable Long id,
                                                    @Valid @RequestBody CotizacionEstadoRequest request,
                                                    @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.actualizarCotizacion(id, request.estado(), principal);
    }

    @GetMapping("/ordenes/{id}/pagos")
    public PagosResumenResponse pagos(@PathVariable Long id,
                                      @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.listarPagos(id, principal);
    }

    @PostMapping("/ordenes/{id}/pagos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ROLE_Administrador','ROLE_Recepcionista')")
    public PagosResumenResponse registrarPago(@PathVariable Long id,
                                               @Valid @RequestBody PagoCreateRequest request,
                                               @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.registrarPago(id, request, principal);
    }
}
