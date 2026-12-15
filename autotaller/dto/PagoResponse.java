package pe.unsa.autotaller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse(Long id, BigDecimal monto, String medioPago, String referencia, LocalDateTime fechaPago) { }
