package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import java.util.UUID;

public record ProductResponse(UUID id, String name, int stock) {
    public static ProductResponse fromDomain(com.deiwmonsalve.franchisecatalog.domain.model.Product product) {
        return new ProductResponse(product.id(), product.name(), product.stock());
    }
}
