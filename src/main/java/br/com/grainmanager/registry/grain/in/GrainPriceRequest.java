package br.com.grainmanager.registry.grain.in;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record GrainPriceRequest(
        @NotNull(message = "Preço de compra é obrigatório")
        @DecimalMin(value = "0.01", message = "Preço de compra deve ser maior que zero")
        BigDecimal purchasePrice
) {}

