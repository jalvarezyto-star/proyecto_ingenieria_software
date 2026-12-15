package pe.unsa.autotaller.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;

public record CotizacionCreateRequest(@NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal monto) { }
