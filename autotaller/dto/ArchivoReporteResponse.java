package pe.unsa.autotaller.dto;

public record ArchivoReporteResponse(byte[] contenido, String contentType, String nombreArchivo) { }
