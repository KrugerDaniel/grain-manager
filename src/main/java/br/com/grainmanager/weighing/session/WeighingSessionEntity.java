package br.com.grainmanager.weighing.session;

import br.com.grainmanager.registry.scale.ScaleEntity;
import br.com.grainmanager.registry.transaction.model.TransactionEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "weighing_session")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WeighingSessionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id")
    TransactionEntity transaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scale_id", nullable = false)
    ScaleEntity scale;

    @Column(name = "license_plate", nullable = false, length = 10)
    String licensePlate;

    @Column(name = "gross_weight_kg", nullable = false, precision = 10, scale = 3)
    BigDecimal grossWeightKg;

    @Column(name = "tare_kg", nullable = false, precision = 10, scale = 3)
    BigDecimal tareKg;

    @Column(name = "net_weight_kg", nullable = false, precision = 10, scale = 3)
    BigDecimal netWeightKg;

    @Column(name = "purchase_price", nullable = false, precision = 12, scale = 2)
    BigDecimal purchasePrice;

    @Column(name = "profit_margin_pct", nullable = false, precision = 5, scale = 2)
    BigDecimal profitMarginPct;

    @Column(name = "sale_price", nullable = false, precision = 12, scale = 2)
    BigDecimal salePrice;

    @Column(name = "total_cost", nullable = false, precision = 14, scale = 2)
    BigDecimal totalCost;

    @Column(name = "total_revenue", nullable = false, precision = 14, scale = 2)
    BigDecimal totalRevenue;

    @Column(name = "weighed_at", nullable = false)
    LocalDateTime weighedAt;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 100)
    String idempotencyKey;
}
