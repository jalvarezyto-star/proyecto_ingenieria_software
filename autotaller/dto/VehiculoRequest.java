package pe.unsa.autotaller.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;

public record VehiculoRequest(

        @NotNull
        @Positive
        Long clienteId,

        @NotBlank
        @Size(max = 10)
        String placa,

        @NotBlank
        @Size(max = 40)
        String marca,

        @NotBlank
        @Size(max = 40)
        String modelo,

        @Min(1900)
        Integer anio,

        @Size(max = 30)
        String color,

        @Size(max = 20)
        String combustible

) {
}
