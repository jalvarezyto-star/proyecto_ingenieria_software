package pe.unsa.autotaller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;

public record PagoCreateRequest(
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal monto,
        @NotBlank @Size(max = 30) String medioPago,
        @Size(max = 100) String referencia
) { }
