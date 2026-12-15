package pe.unsa.autotaller.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.unsa.autotaller.dao.OrdenServicioRepository;
import pe.unsa.autotaller.dao.PagoRepository;
import pe.unsa.autotaller.dto.*;
import pe.unsa.autotaller.exception.IllegalReportFormatException;
import pe.unsa.autotaller.model.OrdenServicio;

@Service
@Transactional(readOnly = true)
public class ReporteService {

    private final OrdenServicioRepository ordenes;
    private final PagoRepository pagos;

    public ReporteService(OrdenServicioRepository ordenes, PagoRepository pagos) {
        this.ordenes = ordenes;
        this.pagos = pagos;
    }

    public List<ReporteIngresoResponse> ingresos(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.plusDays(1).atStartOfDay().minusNanos(1);
        List<OrdenServicio> ordenesPeriodo = ordenes.findByFechaIngresoBetween(inicio, fin);
        Map<LocalDate, AcumuladorIngreso> porFecha = new java.util.TreeMap<>();
        Map<Long, LocalDate> fechaPorOrden = new HashMap<>();
        for (OrdenServicio orden : ordenesPeriodo) {
            LocalDate fecha = orden.getFechaIngreso().toLocalDate();
            fechaPorOrden.put(orden.getId(), fecha);
            AcumuladorIngreso acumulador = porFecha.computeIfAbsent(fecha, ignored -> new AcumuladorIngreso());
            acumulador.ordenes++;
            acumulador.ingreso = acumulador.ingreso.add(orden.getTotal());
        }
        if (!fechaPorOrden.isEmpty()) {
            for (var pago : pagos.findByOrden_IdIn(new ArrayList<>(fechaPorOrden.keySet()))) {
                porFecha.get(fechaPorOrden.get(pago.getOrden().getId())).cobrado =
                        porFecha.get(fechaPorOrden.get(pago.getOrden().getId())).cobrado.add(pago.getMonto());
            }
        }
        return porFecha.entrySet().stream()
                .map(e -> new ReporteIngresoResponse(e.getKey(), e.getValue().ordenes,
                        e.getValue().ingreso, e.getValue().cobrado))
                .toList();
    }

    public List<ReporteProductividadResponse> productividad(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        List<OrdenServicio> periodo = ordenes.findByFechaIngresoBetween(desde.atStartOfDay(),
                hasta.plusDays(1).atStartOfDay().minusNanos(1));
        Map<String, AcumuladorProductividad> agrupado = new java.util.TreeMap<>();
        for (OrdenServicio orden : periodo) {
            AcumuladorProductividad acumulador = agrupado.computeIfAbsent(
                    orden.getMecanico().getNombre(), ignored -> new AcumuladorProductividad());
            acumulador.ordenes++;
            if (orden.getFechaEntrega() != null) {
                acumulador.minutos += Duration.between(orden.getFechaIngreso(), orden.getFechaEntrega()).toMinutes();
                acumulador.completadas++;
            }
        }
        return agrupado.entrySet().stream()
                .map(e -> new ReporteProductividadResponse(e.getKey(), e.getValue().ordenes,
                        e.getValue().completadas == 0 ? null
                                : (double) e.getValue().minutos / e.getValue().completadas / 60.0))
                .toList();
    }

    public List<ReporteDeudaResponse> deudas() {
        List<OrdenServicio> todas = ordenes.findAll();
        Map<Long, BigDecimal> pagado = new HashMap<>();
        if (!todas.isEmpty()) {
            for (var pago : pagos.findByOrden_IdIn(todas.stream().map(OrdenServicio::getId).toList())) {
                pagado.merge(pago.getOrden().getId(), pago.getMonto(), BigDecimal::add);
            }
        }
        return todas.stream().map(orden -> {
                    BigDecimal cobrado = pagado.getOrDefault(orden.getId(), BigDecimal.ZERO);
                    return new ReporteDeudaResponse(orden.getVehiculo().getCliente().getNombres(),
                            orden.getNumero(), orden.getTotal(), cobrado,
                            orden.getTotal().subtract(cobrado).max(BigDecimal.ZERO));
                })
                .filter(row -> row.saldo().signum() > 0)
                .toList();
    }

    public ArchivoReporteResponse exportarIngresos(LocalDate desde, LocalDate hasta, String formato) {
        List<ReporteIngresoResponse> data = ingresos(desde, hasta);
        if ("xlsx".equalsIgnoreCase(formato)) {
            return new ArchivoReporteResponse(crearXlsx(data),
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "ingresos.xlsx");
        }
        if ("pdf".equalsIgnoreCase(formato)) {
            return new ArchivoReporteResponse(crearPdf(data), "application/pdf", "ingresos.pdf");
        }
        throw new IllegalReportFormatException("Formato permitido: xlsx o pdf");
    }

    private byte[] crearXlsx(List<ReporteIngresoResponse> data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Ingresos");
            Row header = sheet.createRow(0);
            String[] nombres = {"Fecha", "Órdenes", "Ingreso", "Cobrado"};
            for (int i = 0; i < nombres.length; i++) {
                header.createCell(i).setCellValue(nombres[i]);
            }
            int rowIndex = 1;
            for (ReporteIngresoResponse item : data) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(item.fecha().toString());
                row.createCell(1).setCellValue(item.ordenes());
                row.createCell(2).setCellValue(item.ingreso().doubleValue());
                row.createCell(3).setCellValue(item.cobrado().doubleValue());
            }
            for (int i = 0; i < nombres.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo generar el archivo XLSX", ex);
        }
    }

    private byte[] crearPdf(List<ReporteIngresoResponse> data) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, output);
            document.open();
            document.add(new Paragraph("Reporte de ingresos"));
            PdfPTable table = new PdfPTable(4);
            for (String title : List.of("Fecha", "Órdenes", "Ingreso", "Cobrado")) {
                table.addCell(title);
            }
            for (ReporteIngresoResponse item : data) {
                table.addCell(item.fecha().toString());
                table.addCell(Long.toString(item.ordenes()));
                table.addCell(item.ingreso().toPlainString());
                table.addCell(item.cobrado().toPlainString());
            }
            document.add(table);
            document.close();
            return output.toByteArray();
        } catch (IOException | DocumentException ex) {
            throw new IllegalStateException("No se pudo generar el archivo PDF", ex);
        }
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Las fechas desde y hasta son obligatorias");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a hasta");
        }
    }

    private static class AcumuladorIngreso {
        private long ordenes;
        private BigDecimal ingreso = BigDecimal.ZERO;
        private BigDecimal cobrado = BigDecimal.ZERO;
    }

    private static class AcumuladorProductividad {
        private long ordenes;
        private long minutos;
        private long completadas;
    }
}
