package com.deiwmonsalve.franchisecatalog.infrastructure.storage;

import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.domain.repository.FranchiseRepository;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryFranchiseRepository implements FranchiseRepository {

    private final Map<UUID, Franchise> storage = new ConcurrentHashMap<>();

    @Override
    public Franchise save(Franchise franchise) {
        storage.put(franchise.id(), franchise);
        return franchise;
    }

    @Override
    public Optional<Franchise> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        String normalized = name.trim();
        return storage.values().stream().anyMatch(franchise -> franchise.name().equalsIgnoreCase(normalized));
    }
}
