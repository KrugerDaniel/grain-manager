package br.com.grainmanager.weighing.stabilization.out;

import java.math.BigDecimal;
import java.time.Instant;

public record WeighingStabilizedEvent(
        String scaleId,
        String licensePlate,
        BigDecimal grossWeightKg,
        Instant stabilizedAt
) {}
