package pe.unsa.autotaller.dto;

import java.math.BigDecimal;

public record DetalleServicioResponse(Long id, Integer servicioId, String nombre,
                                      Integer cantidad, BigDecimal precioUnitario, BigDecimal subtotal) { }
