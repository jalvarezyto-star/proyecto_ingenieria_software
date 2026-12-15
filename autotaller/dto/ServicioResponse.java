package pe.unsa.autotaller.dto;

import java.math.BigDecimal;

public record ServicioResponse(
        Integer id,
        String nombre,
        String descripcion,
        BigDecimal precioBase,
        Boolean activo
) {
}
