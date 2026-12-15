package com.deiwmonsalve.franchisecatalog.domain.model;

import java.util.List;
import java.util.UUID;

public record Franchise(UUID id, String name, List<Branch> branches) {

    public static Franchise create(String name) {
        return new Franchise(UUID.randomUUID(), name.trim(), List.of());
    }
}
