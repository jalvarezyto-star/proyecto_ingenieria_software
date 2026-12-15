package pe.unsa.autotaller.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import pe.unsa.autotaller.model.EstadoOrden;
import pe.unsa.autotaller.model.PrioridadOrden;

public record OrdenResponse(
        Long id, String numero, Long clienteId, String cliente, Long vehiculoId, String placa,
        Long mecanicoId, String mecanico, Integer kilometraje, String fallaReportada,
        String diagnostico, String trabajosRealizados, PrioridadOrden prioridad, EstadoOrden estado,
        LocalDateTime fechaIngreso, LocalDate fechaEntregaEst, BigDecimal total,
        BigDecimal pagado, BigDecimal saldo, List<DetalleServicioResponse> servicios,
        List<DetalleRepuestoResponse> repuestos
) { }
