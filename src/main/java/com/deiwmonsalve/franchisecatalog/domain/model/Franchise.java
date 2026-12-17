package com.deiwmonsalve.franchisecatalog.domain.model;

import com.deiwmonsalve.franchisecatalog.domain.exception.DuplicateResourceException;
import com.deiwmonsalve.franchisecatalog.domain.exception.ResourceNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record Franchise(UUID id, String name, List<Branch> branches) {

    public static Franchise create(String name) {
        return new Franchise(UUID.randomUUID(), name.trim(), List.of());
    }

    public Franchise addBranch(Branch branch) {
        String normalizedName = branch.name().trim();
        boolean branchExists = this.branches.stream().anyMatch(b -> b.name().equalsIgnoreCase(normalizedName));

        if (branchExists) {
            throw new DuplicateResourceException("Branch name already exists");
        }

        List<Branch> updatedBranches = new ArrayList<>(this.branches);
        updatedBranches.add(branch);
        return new Franchise(this.id, this.name, List.copyOf(updatedBranches));
    }

    public Franchise replaceBranch(Branch updatedBranch) {
        List<Branch> updatedBranches = this.branches.stream()
                .map(b -> b.id().equals(updatedBranch.id()) ? updatedBranch : b)
                .toList();
        return new Franchise(this.id, this.name, updatedBranches);
    }

    public List<BranchTopProduct> findMaxStockProductsPerBranch() {
        return this.branches.stream()
                .flatMap(branch -> branch
                        .findTopStockProduct()
                        .map(product -> new BranchTopProduct(
                                branch.id(), branch.name(), product.id(), product.name(), product.stock()))
                        .stream())
                .toList();
    }

    public Franchise updateProductStock(UUID branchId, UUID productId, int newStock) {
        boolean branchExists =
                this.branches.stream().anyMatch(branch -> branch.id().equals(branchId));
        if (!branchExists) {
            throw new ResourceNotFoundException("Branch not found");
        }
        List<Branch> updatedBranches = this.branches.stream()
                .map(branch -> branch.id().equals(branchId) ? branch.updateProductStock(productId, newStock) : branch)
                .toList();
        return new Franchise(this.id, this.name, updatedBranches);
    }

    public Franchise updateName(String newName) {
        return new Franchise(this.id, newName, this.branches);
    }
}
