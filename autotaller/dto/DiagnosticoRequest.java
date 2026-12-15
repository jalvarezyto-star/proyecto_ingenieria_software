package pe.unsa.autotaller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DiagnosticoRequest(
        @NotBlank @Size(max = 2000) String diagnostico,
        @NotBlank @Size(max = 2000) String trabajosRealizados
) { }
