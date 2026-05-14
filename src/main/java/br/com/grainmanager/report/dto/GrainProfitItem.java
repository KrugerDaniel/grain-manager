package br.com.grainmanager.report.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record GrainProfitItem(
        UUID grainId,
        String grainName,
        BigDecimal totalCost,
        BigDecimal totalRevenue,
        BigDecimal grossProfit,
        BigDecimal averageMarginPct,
        BigDecimal currentStockKg,
        long weighingsCount,
        BigDecimal totalNetWeightTon
) {}
