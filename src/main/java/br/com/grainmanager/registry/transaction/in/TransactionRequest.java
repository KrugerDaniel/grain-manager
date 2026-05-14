package br.com.grainmanager.registry.transaction.in;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record TransactionRequest(
        @NotNull(message = "Caminhão é obrigatório")
        UUID truckId,

        @NotNull(message = "Tipo de grão é obrigatório")
        UUID grainId,

        @NotNull(message = "Filial é obrigatória")
        UUID branchId
) {}

