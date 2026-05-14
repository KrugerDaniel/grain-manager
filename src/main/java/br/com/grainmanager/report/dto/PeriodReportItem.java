package br.com.grainmanager.report.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PeriodReportItem(
        LocalDate period,
        BigDecimal totalCostBrl,
        BigDecimal totalRevenueBrl,
        BigDecimal grossProfitBrl,
        BigDecimal averageMarginPct,
        long weighingsCount,
        BigDecimal totalNetWeightTon
) {}
