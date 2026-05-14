package br.com.grainmanager.report.dto;

import java.time.LocalDateTime;

public record AlertItem(
        AlertType alertType,
        AlertSeverity severity,
        LocalDateTime occurredAt,
        String scaleId,
        String licensePlate,
        String message
) {
    public enum AlertType {
        NO_TRANSACTION,
        ANOMALOUS_WEIGHT
    }

    public enum AlertSeverity {
        WARNING,
        CRITICAL
    }
}
