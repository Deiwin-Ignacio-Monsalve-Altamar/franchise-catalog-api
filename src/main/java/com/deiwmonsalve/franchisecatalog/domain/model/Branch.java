package com.deiwmonsalve.franchisecatalog.domain.model;

import com.deiwmonsalve.franchisecatalog.domain.exception.DuplicateResourceException;
import com.deiwmonsalve.franchisecatalog.domain.exception.ResourceNotFoundException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public record Branch(UUID id, String name, List<Product> products) {
    public static Branch create(String name) {
        return new Branch(UUID.randomUUID(), name.trim(), List.of());
    }

    public Branch addProduct(Product product) {
        boolean productExists = this.products.stream()
                .anyMatch(p -> p.name().equalsIgnoreCase(product.name().trim()));
        if (productExists) {
            throw new DuplicateResourceException("Product name already exists");
        }
        List<Product> updatedProducts = new ArrayList<>(this.products);
        updatedProducts.add(product);
        return new Branch(this.id, this.name, List.copyOf(updatedProducts));
    }

    public Optional<Branch> removeProduct(UUID productId) {
        boolean productExists = this.products.stream().anyMatch(p -> p.id().equals(productId));
        if (!productExists) {
            return Optional.empty();
        }

        List<Product> updatedProducts =
                this.products.stream().filter(p -> !p.id().equals(productId)).toList();

        return Optional.of(new Branch(this.id, this.name, updatedProducts));
    }

    public Optional<Product> findTopStockProduct() {
        return this.products.stream().max(Comparator.comparingInt(Product::stock));
    }

    public Branch updateProductStock(UUID productId, int newStock) {
        boolean productExists =
                this.products.stream().anyMatch(product -> product.id().equals(productId));
        if (!productExists) {
            throw new ResourceNotFoundException("Product not found");
        }

        List<Product> updatedProducts = this.products.stream()
                .map(product -> product.id().equals(productId) ? product.withSock(newStock) : product)
                .toList();

        return new Branch(this.id, this.name, updatedProducts);
    }

    public Branch rename(String newName) {
        return new Branch(this.id, newName, this.products);
    }

    public Branch replaceProduct(Product updatedProduct) {
        List<Product> updatedProducts = this.products.stream()
                .map(p -> p.id().equals(updatedProduct.id()) ? updatedProduct : p)
                .toList();
        return new Branch(this.id, this.name, updatedProducts);
    }
}
