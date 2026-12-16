package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import com.deiwmonsalve.franchisecatalog.infrastructure.web.id.ResourceIdCodec;

/**
 * Product details returned by the API.
 *
 * @param id product ID ({@code PR_<uuid>})
 * @param name product name
 * @param stock available stock quantity
 */
public record ProductResponse(String id, String name, int stock) {
    public static ProductResponse fromDomain(com.deiwmonsalve.franchisecatalog.domain.model.Product product) {
        return new ProductResponse(ResourceIdCodec.encodeProductId(product.id()), product.name(), product.stock());
    }
}
