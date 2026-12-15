package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import java.util.UUID;

/**
 * Response payload representing a registered franchise.
 *
 * @param id unique identifier of the franchise
 * @param name name of the franchise
 */
public record FranchiseResponse(UUID id, String name) {
    public static FranchiseResponse fromDomain(com.deiwmonsalve.franchisecatalog.domain.model.Franchise franchise) {
        return new FranchiseResponse(franchise.id(), franchise.name());
    }
}
