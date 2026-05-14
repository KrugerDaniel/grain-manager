package br.com.grainmanager.auth.scale.in;

import jakarta.validation.constraints.NotBlank;

public record ScaleAuthRequest(
        @NotBlank String scaleId,
        @NotBlank String apiKey
) {}

