package br.com.grainmanager.registry.truck.in;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.util.UUID;

public record TruckRequest(
        @NotBlank(message = "Placa é obrigatória")
        @Pattern(
                regexp = "[A-Z]{3}\\d[A-Z0-9]\\d{2}",
                message = "Placa inválida. Use o formato Mercosul (ABC1D23) ou antigo (ABC1234)"
        )
        String licensePlate,

        @NotNull(message = "Tara é obrigatória")
        @DecimalMin(value = "500.0", message = "Tara deve ser de no mínimo 500 kg")
        BigDecimal tareKg,

        @NotNull(message = "Filial é obrigatória")
        UUID branchId
) {}

