package br.com.grainmanager.registry.grain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GrainRepository extends JpaRepository<GrainEntity, UUID> {

    boolean existsByNameIgnoreCase(String name);

    Optional<GrainEntity> findByNameIgnoreCaseAndIdNot(String name, UUID id);
}
