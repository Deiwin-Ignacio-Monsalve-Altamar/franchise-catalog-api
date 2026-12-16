package com.deiwmonsalve.franchisecatalog.application.service;

import com.deiwmonsalve.franchisecatalog.domain.exception.DuplicateResourceException;
import com.deiwmonsalve.franchisecatalog.domain.model.Branch;
import com.deiwmonsalve.franchisecatalog.domain.model.BranchTopProduct;
import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.domain.model.Product;
import com.deiwmonsalve.franchisecatalog.domain.repository.FranchiseRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FranchiseService {

    private final FranchiseRepository franchiseRepository;

    public FranchiseService(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Franchise createFranchise(String name) {
        if (franchiseRepository.existsByNameIgnoreCase(name.trim())) {
            throw new DuplicateResourceException("Franchise name already exists");
        }
        return franchiseRepository.save(Franchise.create(name));
    }

    public Branch addBranch(UUID franchiseId, String branchName) {
        Franchise franchise = findFranchiseOrThrow(franchiseId);
        Branch newBranch = Branch.create(branchName);
        franchiseRepository.save(franchise.addBranch(newBranch));
        return newBranch;
    }

    public Product addProduct(UUID franchiseId, UUID branchId, String productName, int stock) {
        Franchise franchise = findFranchiseOrThrow(franchiseId);
        Branch branch = findBranchOrThrow(franchise, branchId);

        Product newProduct = Product.create(productName, stock);
        saveUpdatedBranch(franchise, branch.addProduct(newProduct));

        return newProduct;
    }

    public void deleteProduct(UUID franchiseId, UUID branchId, UUID productId) {
        Franchise franchise = findFranchiseOrThrow(franchiseId);
        Branch branch = findBranchOrThrow(franchise, branchId);

        Branch updatedBranch = branch.removeProduct(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        saveUpdatedBranch(franchise, updatedBranch);
    }

    private Franchise findFranchiseOrThrow(UUID franchiseId) {
        return franchiseRepository
                .findById(franchiseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Franchise not found"));
    }

    private Branch findBranchOrThrow(Franchise franchise, UUID branchId) {
        return franchise.branches().stream()
                .filter(branch -> branch.id().equals(branchId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found"));
    }

    private void saveUpdatedBranch(Franchise franchise, Branch updatedBranch) {
        franchiseRepository.save(franchise.replaceBranch(updatedBranch));
    }

    public List<BranchTopProduct> getMaxStockProductsByFranchiseId(UUID franchiseId) {
        Franchise franchise = findFranchiseOrThrow(franchiseId);
        return franchise.findMaxStockProductsPerBranch();
    }
}
