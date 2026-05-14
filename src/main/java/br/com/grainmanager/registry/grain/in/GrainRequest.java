package br.com.grainmanager.registry.grain.in;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record GrainRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 255, message = "Nome deve ter no máximo 255 caracteres")
        String name,

        @NotNull(message = "Preço de compra por tonelada é obrigatório")
        @DecimalMin(value = "0.01", message = "Preço de compra deve ser maior que zero")
        BigDecimal purchasePrice,

        @NotNull(message = "Estoque máximo é obrigatório")
        @DecimalMin(value = "0.001", message = "Estoque máximo deve ser maior que zero")
        BigDecimal stockMaxKg
) {}

