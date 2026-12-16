package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import com.deiwmonsalve.franchisecatalog.domain.model.Product;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.id.ResourceIdCodec;

/**
 * Response payload returned when update a product's stock.
 *
 * @param id encoded public identifier of the product
 * @param name name of the updated product
 * @param stock updated available stock quantity
 * @param message confirmation message
 */
public record ProductStockUpdatedResponse(String id, String name, int stock, String message) {

    public static ProductStockUpdatedResponse fromDomain(Product product) {
        return new ProductStockUpdatedResponse(
                ResourceIdCodec.encodeProductId(product.id()),
                product.name(),
                product.stock(),
                "Product stock updated successfully");
    }
}
