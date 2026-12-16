package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload used to update the stock of a product.
 *
 * @param stock new stock quantity for the product.
 */
public record UpdateProductStockRequest(
        @NotNull(message = "Product stock is required")
                @Min(value = 0, message = "Product stock must be greater than or equal to 0")
                Integer stock) {}
