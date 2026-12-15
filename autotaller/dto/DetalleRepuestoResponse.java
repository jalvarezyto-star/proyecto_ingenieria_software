package pe.unsa.autotaller.dto;

import java.math.BigDecimal;

public record DetalleRepuestoResponse(Long id, Long repuestoId, String codigo, String nombre,
                                      Integer cantidad, BigDecimal precioUnitario, BigDecimal subtotal) { }
