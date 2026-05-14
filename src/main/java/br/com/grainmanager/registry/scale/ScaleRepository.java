package br.com.grainmanager.registry.scale;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ScaleRepository extends JpaRepository<ScaleEntity, String> {

    List<ScaleEntity> findByBranch_Id(UUID branchId);

    List<ScaleEntity> findByActiveTrue();
}
