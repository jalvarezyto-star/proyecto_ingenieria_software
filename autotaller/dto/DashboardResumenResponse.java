package pe.unsa.autotaller.dto;

import java.math.BigDecimal;

public record DashboardResumenResponse(long ordenes, BigDecimal ingresos, long enProceso,
                                       long repuestosStockBajo) { }
