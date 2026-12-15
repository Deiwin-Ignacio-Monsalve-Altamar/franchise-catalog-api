package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import com.deiwmonsalve.franchisecatalog.domain.model.Branch;
import java.util.UUID;

/**
 * Response payload representing a registered branch.
 *
 * @param id unique identifier of the branch
 * @param name name of the branch
 */
public record BranchResponse(UUID id, String name) {
    public static BranchResponse fromDomain(Branch branch) {
        return new BranchResponse(branch.id(), branch.name());
    }
}
