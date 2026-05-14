package br.com.grainmanager.report.projection;

import java.math.BigDecimal;

public interface BranchProfitProjection {
    String getBranchId();
    String getBranchName();
    String getBranchState();
    BigDecimal getTotalCost();
    BigDecimal getTotalRevenue();
    BigDecimal getGrossProfit();
    BigDecimal getAverageMarginPct();
    Long getWeighingsCount();
    BigDecimal getTotalNetWeightTon();
}
