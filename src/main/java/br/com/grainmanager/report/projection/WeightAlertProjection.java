package br.com.grainmanager.report.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface WeightAlertProjection {
    String getScaleId();
    String getLicensePlate();
    LocalDateTime getOccurredAt();
    BigDecimal getGrossWeightKg();
}
