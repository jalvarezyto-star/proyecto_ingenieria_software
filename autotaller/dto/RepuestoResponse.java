package pe.unsa.autotaller.dto;

import java.math.BigDecimal;

public record RepuestoResponse(
        Long id,
        String codigo,
        String nombre,
        String categoria,
        Integer stock,
        Integer stockMinimo,
        BigDecimal precioVenta,
        Boolean activo
) {
}
