package com.deiwmonsalve.franchisecatalog.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record Branch(UUID id, String name, List<Product> products) {
    public static Branch create(String name) {
        return new Branch(UUID.randomUUID(), name.trim(), List.of());
    }

    public Branch addProduct(Product product) {
        List<Product> updatedProducts = new ArrayList<>(this.products);
        updatedProducts.add(product);
        return new Branch(this.id, this.name, List.copyOf(updatedProducts));
    }
}
