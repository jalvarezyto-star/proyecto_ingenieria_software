package pe.unsa.autotaller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import pe.unsa.autotaller.model.EstadoOrden;

public record OrdenListResponse(Long id, String numero, String cliente, String placa,
                                String mecanico, EstadoOrden estado, LocalDateTime ingreso,
                                BigDecimal total) { }
