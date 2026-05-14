package br.com.grainmanager.weighing.intake.in;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record WeighingReadingRequest(
        @NotBlank(message = "scaleId é obrigatório")
        String scaleId,

        @NotBlank(message = "plate é obrigatório")
        @Pattern(regexp = "[A-Z]{3}\\d[A-Z0-9]\\d{2}", message = "Placa inválida")
        String plate,

        @NotNull(message = "weight é obrigatório")
        @DecimalMin(value = "0.001", message = "Peso deve ser maior que zero")
        BigDecimal weight
) {}
