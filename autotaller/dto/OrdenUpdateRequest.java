package pe.unsa.autotaller.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import pe.unsa.autotaller.model.PrioridadOrden;

public record OrdenUpdateRequest(
        @NotBlank @Size(min = 10, max = 500) String fallaReportada,
        @NotNull PrioridadOrden prioridad,
        @NotNull Long mecanicoId,
        LocalDate fechaEntregaEst
) { }
