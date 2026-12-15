package pe.unsa.autotaller.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import pe.unsa.autotaller.model.PrioridadOrden;

public record OrdenCreateRequest(
        @NotNull Long vehiculoId,
        @NotNull Long mecanicoId,
        @NotNull @PositiveOrZero Integer kilometraje,
        @NotBlank @Size(min = 10, max = 500) String fallaReportada,
        @NotNull PrioridadOrden prioridad,
        LocalDate fechaEntregaEst,
        @NotEmpty List<@Valid ServicioItemRequest> servicios,
        List<@Valid RepuestoItemRequest> repuestos
) { }
