package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

import java.util.UUID;

/**
 * Response payload representing the product with the highest stock for a specific branch.
 *
 * @param branchId unique identifier of the branch
 * @param branchName name of the branch
 * @param productId unique identifier of the top-stocked product
 * @param productName name of the top-stocked product
 * @param stock highest inventory quantity available in the branch
 */
public record BranchTopProductResponse(
        UUID branchId, String branchName, UUID productId, String productName, int stock) {
    public static BranchTopProductResponse fromDomain(
            com.deiwmonsalve.franchisecatalog.domain.model.BranchTopProduct branchTopProduct) {
        return new BranchTopProductResponse(
                branchTopProduct.branchId(),
                branchTopProduct.branchName(),
                branchTopProduct.productId(),
                branchTopProduct.productName(),
                branchTopProduct.stock());
    }
}
