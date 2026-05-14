package br.com.grainmanager.registry.scale;

import br.com.grainmanager.registry.branch.BranchEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Table(name = "scale")
@Entity
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScaleEntity {

    @Id
    @Column(length = 50)
    String id;  // ex: "SCALE-SP-001" — configurado no ESP32, não gerado pelo banco

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    BranchEntity branch;

    @Column(name = "api_key_hash", nullable = false)
    String apiKeyHash;

    @Column(nullable = false)
    boolean active;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    LocalDateTime updatedAt;

    public void rotateKey(String newHash) {
        this.apiKeyHash = newHash;
    }

    public void deactivate() {
        this.active = false;
    }
}
