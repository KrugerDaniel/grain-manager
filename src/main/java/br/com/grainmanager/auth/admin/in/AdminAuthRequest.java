package br.com.grainmanager.auth.admin.in;

import jakarta.validation.constraints.NotBlank;

public record AdminAuthRequest(
        @NotBlank String username,
        @NotBlank String password
) {}

