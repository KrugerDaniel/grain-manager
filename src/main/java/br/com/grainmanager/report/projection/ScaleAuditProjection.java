package br.com.grainmanager.report.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface ScaleAuditProjection {
    String getId();
    String getLicensePlate();
    BigDecimal getGrossWeightKg();
    BigDecimal getNetWeightKg();
    String getGrainTypeName();
    LocalDateTime getWeighedAt();
}
