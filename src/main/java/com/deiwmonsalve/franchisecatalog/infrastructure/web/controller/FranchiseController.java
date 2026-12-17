package com.deiwmonsalve.franchisecatalog.infrastructure.web.controller;

import com.deiwmonsalve.franchisecatalog.application.service.FranchiseService;
import com.deiwmonsalve.franchisecatalog.domain.model.Product;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.ApiResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.BranchResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.BranchTopProductResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.CreateBranchRequest;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.CreateFranchiseRequest;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.CreateProductRequest;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.CreateProductsBatchRequest;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.FranchiseResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.MessageResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.ProductResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.ProductStockUpdatedResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.UpdateNameRequest;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.UpdateProductStockRequest;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.id.ResourceIdCodec;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/franchises")
@Tag(name = "Endpoints", description = "REST API endpoints for managing franchises, branches, and product inventory")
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
    public ApiResponse<FranchiseResponse> createFranchise(@Valid @RequestBody CreateFranchiseRequest request) {
        return ApiResponse.of(FranchiseResponse.fromDomain(franchiseService.createFranchise(request.name())));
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
    public ApiResponse<BranchResponse> addBranch(
            @PathVariable String franchiseId, @Valid @RequestBody CreateBranchRequest request) {
        UUID parsedFranchiseId = ResourceIdCodec.decodeFranchiseId(franchiseId);
        return ApiResponse.of(BranchResponse.fromDomain(franchiseService.addBranch(parsedFranchiseId, request.name())));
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
    public ApiResponse<ProductResponse> addProduct(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody CreateProductRequest request) {
        UUID parsedFranchiseId = ResourceIdCodec.decodeFranchiseId(franchiseId);
        UUID parsedBranchId = ResourceIdCodec.decodeBranchId(branchId);
        return ApiResponse.of(ProductResponse.fromDomain(
                franchiseService.addProduct(parsedFranchiseId, parsedBranchId, request.name(), request.stock())));
    }

    /**
     * Adds multiple products with initial stock to an existing branch in a single atomic operation.
     *
     * @param franchiseId unique identifier of the parent franchise
     * @param branchId unique identifier of the target branch
     * @param request payload containing the list of products to create
     * @return the newly created products with their generated identifiers
     */
    @PostMapping("/{franchiseId}/branches/{branchId}/products/batch")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<List<ProductResponse>> addProductsBatch(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody CreateProductsBatchRequest request) {
        UUID parsedFranchiseId = ResourceIdCodec.decodeFranchiseId(franchiseId);
        UUID parsedBranchId = ResourceIdCodec.decodeBranchId(branchId);

        List<Product> productsToCreate = request.products().stream()
                .map(item -> Product.create(item.name().trim(), item.stock()))
                .toList();

        List<ProductResponse> created =
                franchiseService.addProductsToBranch(parsedFranchiseId, parsedBranchId, productsToCreate).stream()
                        .map(ProductResponse::fromDomain)
                        .toList();

        return ApiResponse.of(created);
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
    public ApiResponse<MessageResponse> deleteProduct(
            @PathVariable String franchiseId, @PathVariable String branchId, @PathVariable String productId) {
        UUID parsedFranchiseId = ResourceIdCodec.decodeFranchiseId(franchiseId);
        UUID parsedBranchId = ResourceIdCodec.decodeBranchId(branchId);
        UUID parsedProductId = ResourceIdCodec.decodeProductId(productId);
        franchiseService.deleteProduct(parsedFranchiseId, parsedBranchId, parsedProductId);
        return ApiResponse.of(new MessageResponse(productId, "Product deleted successfully"));
    }

    /**
     * Returns the top-stocked product per branch.
     *
     * @param franchiseId franchise ID ({@code FR_<uuid>})
     * @return branches with their highest-stock product
     */
    @GetMapping("/{franchiseId}/max-stock-products")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<List<BranchTopProductResponse>> getMaxStockProducts(@PathVariable String franchiseId) {
        UUID parsedFranchiseId = ResourceIdCodec.decodeFranchiseId(franchiseId);
        return ApiResponse.of(franchiseService.getMaxStockProductsByFranchiseId(parsedFranchiseId).stream()
                .map(BranchTopProductResponse::fromDomain)
                .toList());
    }

    /**
     * Updates the available stock of an existing product within a branch.
     *
     * @param franchiseId unique identifier of the parent franchise
     * @param branchId unique identifier of the target branch
     * @param productId unique identifier of the product to update
     * @param request payload containing the new stock value
     * @return the updated product details with a confirmation message
     */
    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/stock")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ProductStockUpdatedResponse> updateProductStock(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId,
            @Valid @RequestBody UpdateProductStockRequest request) {
        UUID parsedFranchiseId = ResourceIdCodec.decodeFranchiseId(franchiseId);
        UUID parsedBranchId = ResourceIdCodec.decodeBranchId(branchId);
        UUID parsedProductId = ResourceIdCodec.decodeProductId(productId);
        return ApiResponse.of(ProductStockUpdatedResponse.fromDomain(franchiseService.updateProductStock(
                parsedFranchiseId, parsedBranchId, parsedProductId, request.stock())));
    }

    /**
     * Updates the name of an existing franchise.
     *
     * @param franchiseId unique identifier of the franchise to update
     * @param request payload containing the new franchise name
     * @return the updated franchise details
     */
    @PatchMapping("/{franchiseId}/name")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<FranchiseResponse> updateFranchiseName(
            @PathVariable String franchiseId, @Valid @RequestBody UpdateNameRequest request) {
        UUID parsedFranchiseId = ResourceIdCodec.decodeFranchiseId(franchiseId);
        return ApiResponse.of(
                FranchiseResponse.fromDomain(franchiseService.updateFranchiseName(parsedFranchiseId, request.name())));
    }

    /**
     * Updates the name of an existing branch with in a franchise.
     *
     * @param franchiseId unique identifier of the parent franchise
     * @param branchId unique identifier of the branch to update
     * @param request payload containing the new branch name
     * @return the updated branch details
     */
    @PatchMapping("/{franchiseId}/branches/{branchId}/name")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<BranchResponse> updateBranchName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody UpdateNameRequest request) {
        UUID parsedFranchiseId = ResourceIdCodec.decodeFranchiseId(franchiseId);
        UUID parsedBranchId = ResourceIdCodec.decodeBranchId(branchId);
        return ApiResponse.of(BranchResponse.fromDomain(
                franchiseService.updateBranchName(parsedFranchiseId, parsedBranchId, request.name())));
    }

    /**
     * Updates the name of an existing product.
     *
     * @param franchiseId unique identifier of the parent franchise
     * @param branchId unique identifier of the target branch
     * @param productId unique identifier of the product to update
     * @param request payload containing the new product name
     * @return the updated product details
     */
    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/name")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ProductResponse> updateProductName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @PathVariable String productId,
            @Valid @RequestBody UpdateNameRequest request) {
        UUID parsedFranchiseId = ResourceIdCodec.decodeFranchiseId(franchiseId);
        UUID parsedBranchId = ResourceIdCodec.decodeBranchId(branchId);
        UUID parsedProductId = ResourceIdCodec.decodeProductId(productId);
        return ApiResponse.of(ProductResponse.fromDomain(franchiseService.updateProductName(
                parsedFranchiseId, parsedBranchId, parsedProductId, request.name())));
    }
}
