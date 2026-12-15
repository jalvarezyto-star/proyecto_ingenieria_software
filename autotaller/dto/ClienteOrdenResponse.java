package pe.unsa.autotaller.dto;

import java.time.LocalDateTime;
import pe.unsa.autotaller.model.EstadoOrden;

public record ClienteOrdenResponse(String numero, String placa, LocalDateTime fecha, EstadoOrden estado) { }
