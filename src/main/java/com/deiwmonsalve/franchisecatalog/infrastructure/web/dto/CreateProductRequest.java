package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload to add a new product to a branch.
 *
 * @param name commercial name of the product
 * @param stock initial available inventory units
 */
public record CreateProductRequest(
        @NotBlank(message = "Product name must not be blank") String name,
        @Min(value = 0, message = "Stock must be a non-negative integer") int stock) {}
