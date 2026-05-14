package br.com.grainmanager.registry.transaction;

import br.com.grainmanager.registry.transaction.model.TransactionEntity;
import br.com.grainmanager.registry.transaction.model.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, UUID> {

    List<TransactionEntity> findByStatus(TransactionStatus status);

    List<TransactionEntity> findByBranch_Id(UUID branchId);

    List<TransactionEntity> findByBranch_IdAndStatus(UUID branchId, TransactionStatus status);

    @Query("""
            SELECT t FROM TransactionEntity t
            WHERE t.truck.id = :truckId
            AND t.status IN ('DISPATCHED', 'WEIGHING')
            ORDER BY t.dispatchedAt DESC
            """)
    List<TransactionEntity> findActiveByTruckId(@Param("truckId") UUID truckId);

    @Query("""
            SELECT t FROM TransactionEntity t
            JOIN t.truck tr
            WHERE tr.licensePlate = :plate
            AND t.status IN ('DISPATCHED', 'WEIGHING')
            ORDER BY t.dispatchedAt DESC
            """)
    Optional<TransactionEntity> findActiveByLicensePlate(@Param("plate") String plate);
}
