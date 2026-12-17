package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Request payload for adding multiple products to a branch in a single atomic operation.
 *
 * @param products list of products to create; must not be empty
 */
public record CreateProductsBatchRequest(
        @NotEmpty(message = "Products list must not be empty") List<@Valid CreateProductRequest> products) {}
