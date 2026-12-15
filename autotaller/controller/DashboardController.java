package pe.unsa.autotaller.controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.unsa.autotaller.dto.*;
import pe.unsa.autotaller.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasAnyAuthority('ROLE_Administrador','ROLE_Recepcionista')")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/resumen")
    public DashboardResumenResponse resumen(@RequestParam LocalDate desde, @RequestParam LocalDate hasta) {
        return service.resumen(desde, hasta);
    }

    @GetMapping("/ingresos-por-mes")
    public List<DashboardMesResponse> ingresosPorMes(@RequestParam int anio) {
        return service.ingresosPorMes(anio);
    }

    @GetMapping("/ordenes-por-estado")
    public List<DashboardEstadoResponse> ordenesPorEstado(@RequestParam LocalDate desde,
                                                           @RequestParam LocalDate hasta) {
        return service.ordenesPorEstado(desde, hasta);
    }

    @GetMapping("/servicios-top")
    public List<DashboardServicioResponse> serviciosTop(@RequestParam LocalDate desde,
                                                         @RequestParam LocalDate hasta,
                                                         @RequestParam int limite) {
        return service.serviciosTop(desde, hasta, limite);
    }
}
