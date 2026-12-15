package com.deiwmonsalve.franchisecatalog.domain.model;

import java.util.UUID;

public record Product(UUID id, String name, int stock) {
    public static Product create(String name, int stock) {
        return new Product(UUID.randomUUID(), name.trim(), stock);
    }
}
