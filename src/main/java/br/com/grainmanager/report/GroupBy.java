package br.com.grainmanager.report;

public enum GroupBy {
    DAY, WEEK, MONTH;

    public String toDateTrunc() {
        return switch (this) {
            case DAY   -> "day";
            case WEEK  -> "week";
            case MONTH -> "month";
        };
    }
}

