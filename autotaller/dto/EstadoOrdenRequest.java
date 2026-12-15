package pe.unsa.autotaller.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.unsa.autotaller.model.EstadoOrden;

public record EstadoOrdenRequest(@NotNull EstadoOrden estado, @Size(max = 500) String comentario) { }
