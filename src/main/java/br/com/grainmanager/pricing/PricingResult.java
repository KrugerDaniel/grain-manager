package br.com.grainmanager.pricing;

import java.math.BigDecimal;

public record PricingResult(
        BigDecimal profitMarginPct,
        BigDecimal salePrice,
        BigDecimal totalCost,
        BigDecimal totalRevenue
) {}
