package pe.unsa.autotaller.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ServicioItemRequest(@NotNull @Positive Integer servicioId, @NotNull @Positive Integer cantidad) { }
