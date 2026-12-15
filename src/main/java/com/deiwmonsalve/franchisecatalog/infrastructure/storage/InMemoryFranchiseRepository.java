package com.deiwmonsalve.franchisecatalog.infrastructure.storage;

import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.domain.repository.FranchiseRepository;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryFranchiseRepository implements FranchiseRepository {

    private final Map<UUID, Franchise> franchises = new ConcurrentHashMap<>();

    @Override
    public Franchise save(Franchise franchise) {
        franchises.put(franchise.id(), franchise);
        return franchise;
    }
}
