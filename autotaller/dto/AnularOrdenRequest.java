package pe.unsa.autotaller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnularOrdenRequest(@NotBlank @Size(max = 500) String comentario) { }
