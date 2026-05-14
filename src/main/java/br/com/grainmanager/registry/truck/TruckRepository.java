package br.com.grainmanager.registry.truck;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TruckRepository extends JpaRepository<TruckEntity, UUID> {

    boolean existsByLicensePlateIgnoreCase(String licensePlate);

    Optional<TruckEntity> findByLicensePlateIgnoreCase(String licensePlate);

    List<TruckEntity> findByActiveTrue();

    List<TruckEntity> findByBranch_Id(UUID branchId);

    List<TruckEntity> findByActiveTrueAndBranch_Id(UUID branchId);

    @Query("""
            SELECT COUNT(t) > 0 FROM TransactionEntity t
            WHERE t.truck.id = :truckId
            AND t.status IN ('DISPATCHED', 'WEIGHING')
            """)
    boolean hasActiveTransaction(@Param("truckId") UUID truckId);
}
