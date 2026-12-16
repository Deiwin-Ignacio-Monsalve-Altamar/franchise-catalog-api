package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import com.deiwmonsalve.franchisecatalog.domain.model.Branch;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.id.ResourceIdCodec;

/**
 * Response payload representing a registered branch.
 *
 * @param id unique identifier of the branch
 * @param name name of the branch
 */
public record BranchResponse(String id, String name) {
    public static BranchResponse fromDomain(Branch branch) {
        return new BranchResponse(ResourceIdCodec.encodeBranchId(branch.id()), branch.name());
    }
}
