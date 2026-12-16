package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.id.ResourceIdCodec;

/**
 * Response payload representing a registered franchise.
 *
 * @param id unique identifier of the franchise
 * @param name name of the franchise
 */
public record FranchiseResponse(String id, String name) {
    public static FranchiseResponse fromDomain(Franchise franchise) {
        return new FranchiseResponse(ResourceIdCodec.encodeFranchiseId(franchise.id()), franchise.name());
    }
}
