package br.com.grainmanager.report.projection;

import java.math.BigDecimal;

public interface TruckRankingProjection {
    String getTruckId();
    String getLicensePlate();
    String getBranchName();
    BigDecimal getTotalNetWeightTon();
    Long getTripsCount();
    BigDecimal getAvgNetWeightTonPerTrip();
    BigDecimal getTotalRevenueBrl();
}
