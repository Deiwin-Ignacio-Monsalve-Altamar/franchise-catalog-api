package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload to create a new franchise.
 *
 * @param name name of the franchise
 */
public record CreateFranchiseRequest(@NotBlank(message = "Franchise name must not be blank") String name) {}
