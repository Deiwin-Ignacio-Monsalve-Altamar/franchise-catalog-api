package com.deiwmonsalve.franchisecatalog.domain.model;

import java.util.UUID;

public record Product(UUID id, String name, int stock) {
    public static Product create(String name, int stock) {
        return new Product(UUID.randomUUID(), name.trim(), stock);
    }

    public Product withSock(int newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("Product stock must be greater than or equal to 0");
        }
        return new Product(this.id, this.name, newStock);
    }

    public Product rename(String newName) {
        return new Product(this.id, newName, this.stock);
    }
}
