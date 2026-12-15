package com.deiwmonsalve.franchisecatalog.domain.model;

import java.util.List;
import java.util.UUID;

public record Branch(UUID id, String name, List<Product> products) {
    public static Branch create(String name) {
        return new Branch(UUID.randomUUID(), name.trim(), List.of());
    }
}
