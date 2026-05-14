package br.com.grainmanager.pricing;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PricingService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);

    BigDecimal minMarginPct;
    BigDecimal maxMarginPct;

    public PricingService(
            @Value("${pricing.margin.min-pct:5.0}") BigDecimal minMarginPct,
            @Value("${pricing.margin.max-pct:20.0}") BigDecimal maxMarginPct
    ) {
        this.minMarginPct = minMarginPct;
        this.maxMarginPct = maxMarginPct;
    }

    public PricingResult calculate(
            BigDecimal purchasePrice,
            BigDecimal stockKg,
            BigDecimal stockMaxKg,
            BigDecimal netWeightKg
    ) {
        final BigDecimal marginPct = calculateMargin(stockKg, stockMaxKg);

        final BigDecimal salePrice = purchasePrice
                .multiply(BigDecimal.ONE.add(marginPct.divide(HUNDRED, 10, RoundingMode.HALF_UP)))
                .setScale(2, RoundingMode.HALF_UP);

        final BigDecimal netWeightTon = netWeightKg.divide(THOUSAND, 10, RoundingMode.HALF_UP);

        final BigDecimal totalCost = netWeightTon.multiply(purchasePrice).setScale(2, RoundingMode.HALF_UP);
        final BigDecimal totalRevenue = netWeightTon.multiply(salePrice).setScale(2, RoundingMode.HALF_UP);

        return new PricingResult(marginPct, salePrice, totalCost, totalRevenue);
    }

    /**
     * Margin = maxMargin - (maxMargin - minMargin) × (stockAtual / stockMax)
     * Ranged values [minMargin, maxMargin].
     * If stockMax is zero, applies max margem.
     */
    private BigDecimal calculateMargin(BigDecimal stockKg, BigDecimal stockMaxKg) {
        if (stockMaxKg.compareTo(BigDecimal.ZERO) == 0) {
            return maxMarginPct;
        }
        final BigDecimal ratio = stockKg.divide(stockMaxKg, 10, RoundingMode.HALF_UP);
        final BigDecimal margin = maxMarginPct.subtract(
                maxMarginPct.subtract(minMarginPct).multiply(ratio)
        ).setScale(2, RoundingMode.HALF_UP);

        return margin.max(minMarginPct).min(maxMarginPct);
    }
}

