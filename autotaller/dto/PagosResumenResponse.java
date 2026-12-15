package pe.unsa.autotaller.dto;

import java.math.BigDecimal;
import java.util.List;

public record PagosResumenResponse(List<PagoResponse> pagos, BigDecimal total, BigDecimal pagado, BigDecimal saldo) { }
