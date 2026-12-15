package pe.unsa.autotaller.dto;

import java.time.LocalDateTime;

public record HistorialOrdenResponse(LocalDateTime fecha, String estado, String usuario, String comentario) { }
