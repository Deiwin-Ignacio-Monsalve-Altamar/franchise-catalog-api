package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for updating the name of an existing resource (franchise, branch, or product).
 *
 * @param name the new name to assign.
 */
public record UpdateNameRequest(
        @NotBlank(message = "Name must not be blank") @Size(max = 100, message = "Name must not exceed 100 characters")
                String name) {}
