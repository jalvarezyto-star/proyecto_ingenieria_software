package pe.unsa.autotaller.dto;

import jakarta.validation.constraints.NotNull;
import pe.unsa.autotaller.model.EstadoCotizacion;

public record CotizacionEstadoRequest(@NotNull EstadoCotizacion estado) { }
