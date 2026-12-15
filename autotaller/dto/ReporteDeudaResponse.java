package pe.unsa.autotaller.dto;

import java.math.BigDecimal;

public record ReporteDeudaResponse(String cliente, String orden, BigDecimal total,
                                   BigDecimal pagado, BigDecimal saldo) { }
