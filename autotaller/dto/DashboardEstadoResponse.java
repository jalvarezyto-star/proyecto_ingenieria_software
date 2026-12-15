package pe.unsa.autotaller.dto;

import pe.unsa.autotaller.model.EstadoOrden;

public record DashboardEstadoResponse(EstadoOrden estado, long cantidad) { }
