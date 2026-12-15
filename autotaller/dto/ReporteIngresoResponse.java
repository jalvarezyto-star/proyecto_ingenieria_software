package pe.unsa.autotaller.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReporteIngresoResponse(LocalDate fecha, long ordenes, BigDecimal ingreso, BigDecimal cobrado) { }
