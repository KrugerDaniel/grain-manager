package br.com.grainmanager.weighing.session;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface WeighingSessionRepository extends JpaRepository<WeighingSessionEntity, UUID> {

    boolean existsByIdempotencyKey(String idempotencyKey);
}
