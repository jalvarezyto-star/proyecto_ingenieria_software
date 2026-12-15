package pe.unsa.autotaller.dto;

import java.math.BigDecimal;

public record AgregarRepuestoResponse(DetalleRepuestoResponse detalle, BigDecimal nuevoTotal) { }
