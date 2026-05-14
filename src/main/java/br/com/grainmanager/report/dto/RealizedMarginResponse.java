package br.com.grainmanager.report.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RealizedMarginResponse(
        LocalDate from,
        LocalDate to,
        BigDecimal averageMarginPct,
        BigDecimal minMarginPct,
        BigDecimal maxMarginPct,
        List<GrainMarginItem> byGrainType
) {
    public record GrainMarginItem(
            String grainTypeName,
            BigDecimal averageMarginPct,
            BigDecimal totalGrossProfitBrl
    ) {}
}
