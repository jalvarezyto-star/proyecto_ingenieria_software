package pe.unsa.autotaller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ServicioRequest(
        @NotBlank @Size(max = 100) String nombre,
        @Size(max = 200) String descripcion,
        @NotNull @Positive BigDecimal precioBase
) {
}
