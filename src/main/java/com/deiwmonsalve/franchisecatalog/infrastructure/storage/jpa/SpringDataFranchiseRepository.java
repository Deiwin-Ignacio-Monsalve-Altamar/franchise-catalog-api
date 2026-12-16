package com.deiwmonsalve.franchisecatalog.infrastructure.storage.jpa;

import com.deiwmonsalve.franchisecatalog.infrastructure.storage.entity.FranchiseEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataFranchiseRepository extends JpaRepository<FranchiseEntity, UUID> {
    @Override
    @EntityGraph(attributePaths = {"branches", "branches.products"})
    Optional<FranchiseEntity> findById(UUID id);

    boolean existsByNameIgnoreCase(String name);
}
