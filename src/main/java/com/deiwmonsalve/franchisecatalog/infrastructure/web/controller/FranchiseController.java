package com.deiwmonsalve.franchisecatalog.infrastructure.web.controller;

import com.deiwmonsalve.franchisecatalog.application.service.FranchiseService;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.BranchResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.BranchTopProductResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.CreateBranchRequest;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.CreateFranchiseRequest;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.CreateProductRequest;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.FranchiseResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.MessageResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.ProductResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/franchises")
public class FranchiseController {

    private final FranchiseService franchiseService;

    public FranchiseController(FranchiseService franchiseService) {
        this.franchiseService = franchiseService;
    }

    /**
     * Registers a new franchise in the catalog.
     *
     * @param request payload that contains the franchise name
     * @return the newly created franchise with its generated identifier
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FranchiseResponse createFranchise(@RequestBody CreateFranchiseRequest request) {
        return FranchiseResponse.fromDomain(franchiseService.createFranchise(request.name()));
    }

    /**
     * Adds a new branch to an existing franchise.
     *
     * @param franchiseId unique identifier of the parent franchise
     * @param request payload containing the branch name
     * @return the newly created branch with its generated identifier
     */
    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public BranchResponse addBranch(@PathVariable UUID franchiseId, @RequestBody CreateBranchRequest request) {
        return BranchResponse.fromDomain(franchiseService.addBranch(franchiseId, request.name()));
    }

    /**
     * Adds a new product with initial stock to an existing branch.
     *
     * @param franchiseId unique identifier of the parent franchise
     * @param branchId unique identifier of the target branch
     * @param request payload containing the product name and stock
     * @return the newly created product with its generated identifier
     */
    @PostMapping("/{franchiseId}/branches/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse addProduct(
            @PathVariable UUID franchiseId, @PathVariable UUID branchId, @RequestBody CreateProductRequest request) {
        return ProductResponse.fromDomain(
                franchiseService.addProduct(franchiseId, branchId, request.name(), request.stock()));
    }

    /**
     * Delete a product from an existing branch.
     *
     * @param franchiseId unique identifier of the parent franchise
     * @param branchId unique identifier of the target branch
     * @param productId unique identifier of the product to be deleted
     */
    @DeleteMapping("/{franchiseId}/branches/{branchId}/products/{productId}")
    @ResponseStatus(HttpStatus.OK)
    public MessageResponse deleteProduct(
            @PathVariable UUID franchiseId, @PathVariable UUID branchId, @PathVariable UUID productId) {
        franchiseService.deleteProduct(franchiseId, branchId, productId);
        return MessageResponse.of("Product deleted successfully");
    }

    /**
     * Retrieves the product with the highest stock for each branch.
     *
     * @param franchiseId unique identifier of the franchise
     * @return list of branches with their respective highest-stock product
     */
    @GetMapping("/{franchiseId}/max-stock-products")
    @ResponseStatus(HttpStatus.OK)
    public List<BranchTopProductResponse> getMaxStockProducts(@PathVariable UUID franchiseId) {
        return franchiseService.getMaxStockProductsByFranchiseId(franchiseId).stream()
                .map(BranchTopProductResponse::fromDomain)
                .toList();
    }
}
