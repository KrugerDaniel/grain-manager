package br.com.grainmanager.registry.grain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Table(name = "grain")
@Entity
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class GrainEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(nullable = false, unique = true)
    String name;

    @Column(name = "purchase_price", nullable = false, precision = 12, scale = 2)
    BigDecimal purchasePrice;

    @Column(name = "stock_kg", nullable = false, precision = 14, scale = 3)
    BigDecimal stockKg;

    @Column(name = "stock_max_kg", nullable = false, precision = 14, scale = 3)
    BigDecimal stockMaxKg;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    LocalDateTime updatedAt;

    public void update(String name, BigDecimal purchasePrice, BigDecimal stockMaxKg) {
        this.name = name;
        this.purchasePrice = purchasePrice;
        this.stockMaxKg = stockMaxKg;
    }

    public void updatePrice(BigDecimal purchasePricePerTon) {
        this.purchasePrice = purchasePricePerTon;
    }

    public void addStock(BigDecimal kg) {
        this.stockKg = this.stockKg.add(kg);
        if (this.stockKg.compareTo(this.stockMaxKg) > 0) {
            this.stockMaxKg = this.stockKg;
        }
    }
}
