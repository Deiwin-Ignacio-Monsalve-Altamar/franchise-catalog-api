package com.deiwmonsalve.franchisecatalog.domain.repository;

import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import java.util.Optional;
import java.util.UUID;

public interface FranchiseRepository {
    Franchise save(Franchise franchise);

    Optional<Franchise> findById(UUID id);

    boolean existsByNameIgnoreCase(String name);
}
