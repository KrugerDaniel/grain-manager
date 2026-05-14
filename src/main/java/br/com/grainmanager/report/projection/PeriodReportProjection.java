package br.com.grainmanager.report.projection;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface PeriodReportProjection {
    LocalDate getPeriod();
    BigDecimal getTotalCostBrl();
    BigDecimal getTotalRevenueBrl();
    BigDecimal getGrossProfitBrl();
    BigDecimal getAverageMarginPct();
    Long getWeighingsCount();
    BigDecimal getTotalNetWeightTon();
}
