package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

/**
 * Request payload to add a new product to a branch.
 *
 * @param name commercial name of the product
 * @param stock initial available inventory units
 */
public record CreateProductRequest(String name, int stock) {}
