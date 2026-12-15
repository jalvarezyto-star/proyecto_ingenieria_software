package pe.unsa.autotaller.controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.unsa.autotaller.dto.*;
import pe.unsa.autotaller.service.ReporteService;

@RestController
@RequestMapping("/api/reportes")
@PreAuthorize("hasAuthority('ROLE_Administrador')")
public class ReporteController {

    private final ReporteService service;

    public ReporteController(ReporteService service) {
        this.service = service;
    }

    @GetMapping("/ingresos")
    public List<ReporteIngresoResponse> ingresos(@RequestParam LocalDate desde, @RequestParam LocalDate hasta) {
        return service.ingresos(desde, hasta);
    }

    @GetMapping("/productividad")
    public List<ReporteProductividadResponse> productividad(@RequestParam LocalDate desde,
                                                             @RequestParam LocalDate hasta) {
        return service.productividad(desde, hasta);
    }

    @GetMapping("/deudas")
    public List<ReporteDeudaResponse> deudas() {
        return service.deudas();
    }

    @GetMapping("/ingresos/exportar")
    public ResponseEntity<byte[]> exportar(@RequestParam LocalDate desde, @RequestParam LocalDate hasta,
                                          @RequestParam String formato) {
        ArchivoReporteResponse archivo = service.exportarIngresos(desde, hasta, formato);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(archivo.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + archivo.nombreArchivo() + "\"")
                .body(archivo.contenido());
    }
}
