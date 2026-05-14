package br.com.grainmanager.report.projection;

import java.math.BigDecimal;

public interface GrainProfitProjection {
    String getGrainTypeId();
    String getGrainTypeName();
    BigDecimal getTotalCostBrl();
    BigDecimal getTotalRevenueBrl();
    BigDecimal getGrossProfitBrl();
    BigDecimal getAverageMarginPct();
    BigDecimal getCurrentStockKg();
    Long getWeighingsCount();
    BigDecimal getTotalNetWeightTon();
}
