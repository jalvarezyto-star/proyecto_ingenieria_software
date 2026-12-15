package pe.unsa.autotaller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import pe.unsa.autotaller.model.EstadoCotizacion;

public record CotizacionResponse(Long id, BigDecimal monto, EstadoCotizacion estado,
                                 LocalDateTime creadaEn, LocalDateTime actualizadaEn) { }
