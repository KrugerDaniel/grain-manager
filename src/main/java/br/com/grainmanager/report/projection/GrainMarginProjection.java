package br.com.grainmanager.report.projection;

import java.math.BigDecimal;

public interface GrainMarginProjection {
    String getGrainTypeName();
    BigDecimal getAverageMarginPct();
    BigDecimal getTotalGrossProfit();
}
