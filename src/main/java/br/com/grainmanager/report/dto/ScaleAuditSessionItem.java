package br.com.grainmanager.report.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ScaleAuditSessionItem(
        UUID id,
        String licensePlate,
        BigDecimal grossWeightKg,
        BigDecimal netWeightKg,
        String grainTypeName,
        LocalDateTime weighedAt
) {}
