package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import com.deiwmonsalve.franchisecatalog.domain.model.BranchTopProduct;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.id.ResourceIdCodec;

/**
 * Response payload pairing a branch summary with its highest-stock product.
 *
 * @param branch target branch summary
 * @param product top-stocked product in the branch
 */
public record BranchTopProductResponse(BranchSummaryResponse branch, ProductResponse product) {

    public static BranchTopProductResponse fromDomain(BranchTopProduct item) {
        return new BranchTopProductResponse(
                BranchSummaryResponse.of(item.branchId(), item.branchName()),
                new ProductResponse(
                        ResourceIdCodec.encodeProductId(item.productId()), item.productName(), item.stock()));
    }
}
