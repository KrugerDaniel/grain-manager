package br.com.grainmanager.report.projection;

import java.math.BigDecimal;

public interface MarginSummaryProjection {
    BigDecimal getAverageMarginPct();
    BigDecimal getMinMarginPct();
    BigDecimal getMaxMarginPct();
}
