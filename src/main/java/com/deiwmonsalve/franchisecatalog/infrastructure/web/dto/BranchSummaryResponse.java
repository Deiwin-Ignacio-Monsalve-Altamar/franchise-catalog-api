package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import com.deiwmonsalve.franchisecatalog.infrastructure.web.id.ResourceIdCodec;
import java.util.UUID;

public record BranchSummaryResponse(String id, String name) {
    public static BranchSummaryResponse of(UUID id, String branchName) {
        return new BranchSummaryResponse(ResourceIdCodec.encodeBranchId(id), branchName);
    }
}
