package br.com.grainmanager.report.projection;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface StockEvolutionProjection {
    LocalDate getDate();
    BigDecimal getAddedKg();
    Long getWeighingsCount();
}
