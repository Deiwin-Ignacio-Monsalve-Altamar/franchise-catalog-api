package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload to add a new branch to a franchise.
 *
 * @param name commercial name of the branch
 */
public record CreateBranchRequest(@NotBlank(message = "Branch name must not be blank") String name) {}
