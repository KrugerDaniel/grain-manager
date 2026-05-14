package br.com.grainmanager.registry.scale.in;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record ScaleRequest(
        @NotBlank(message = "ID da balança é obrigatório")
        @Pattern(
                regexp = "SCALE-[A-Z]{2}-\\d{3}",
                message = "ID deve seguir o padrão SCALE-UF-NNN (ex: SCALE-SP-001)"
        )
        String id,

        @NotNull(message = "Filial é obrigatória")
        UUID branchId
) {}

