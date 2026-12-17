package com.deiwmonsalve.franchisecatalog.application.service;

import com.deiwmonsalve.franchisecatalog.domain.exception.DuplicateResourceException;
import com.deiwmonsalve.franchisecatalog.domain.exception.ResourceNotFoundException;
import com.deiwmonsalve.franchisecatalog.domain.model.Branch;
import com.deiwmonsalve.franchisecatalog.domain.model.BranchTopProduct;
import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.domain.model.Product;
import com.deiwmonsalve.franchisecatalog.domain.repository.FranchiseRepository;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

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

        Branch updatedBranch =
                branch.removeProduct(productId).orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        saveUpdatedBranch(franchise, updatedBranch);
    }

    private Franchise findFranchiseOrThrow(UUID franchiseId) {
        return franchiseRepository
                .findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));
    }

    private Branch findBranchOrThrow(Franchise franchise, UUID branchId) {
        return franchise.branches().stream()
                .filter(branch -> branch.id().equals(branchId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
    }

    private void saveUpdatedBranch(Franchise franchise, Branch updatedBranch) {
        franchiseRepository.save(franchise.replaceBranch(updatedBranch));
    }

    public List<BranchTopProduct> getMaxStockProductsByFranchiseId(UUID franchiseId) {
        Franchise franchise = findFranchiseOrThrow(franchiseId);
        return franchise.findMaxStockProductsPerBranch();
    }

    @Transactional
    public Product updateProductStock(UUID franchiseId, UUID branchId, UUID productId, int newStock) {
        Franchise franchise = franchiseRepository
                .findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));

        Franchise updatedFranchise = franchise.updateProductStock(branchId, productId, newStock);
        Franchise savedFranchise = franchiseRepository.save(updatedFranchise);

        return savedFranchise.branches().stream()
                .filter(branch -> branch.id().equals(branchId))
                .findFirst()
                .flatMap(branch -> branch.products().stream()
                        .filter(product -> product.id().equals(productId))
                        .findFirst())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    @Transactional
    public Franchise updateFranchiseName(UUID franchiseId, String newName) {
        String trimmedName = newName.trim();
        Franchise franchise = findFranchiseOrThrow(franchiseId);

        if (!franchise.name().equalsIgnoreCase(trimmedName)
                && franchiseRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new DuplicateResourceException("Franchise name already exists");
        }
        Franchise updatedFranchise = franchise.updateName(trimmedName);
        return franchiseRepository.save(updatedFranchise);
    }

    @Transactional
    public Branch updateBranchName(UUID franchiseId, UUID branchId, String newName) {
        String trimmedName = newName.trim();
        Franchise franchise = findFranchiseOrThrow(franchiseId);
        Branch branch = findBranchOrThrow(franchise, branchId);

        if (!branch.name().equalsIgnoreCase(trimmedName)
                && franchise.branches().stream().anyMatch(b -> b.name().equalsIgnoreCase(trimmedName))) {
            throw new DuplicateResourceException("Branch name already exists");
        }

        Branch updatedBranch = branch.rename(trimmedName);
        saveUpdatedBranch(franchise, updatedBranch);

        return updatedBranch;
    }

    @Transactional
    public Product updateProductName(UUID franchiseId, UUID branchId, UUID productId, String newName) {
        String trimmedName = newName.trim();
        Franchise franchise = findFranchiseOrThrow(franchiseId);
        Branch branch = findBranchOrThrow(franchise, branchId);

        Product product = branch.products().stream()
                .filter(p -> p.id().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        boolean productNameExists = branch.products().stream()
                .anyMatch(p -> p.name().equalsIgnoreCase(trimmedName) && !p.id().equals(productId));
        if (productNameExists) {
            throw new DuplicateResourceException("Product name already exists");
        }

        Product updatedProduct = product.rename(trimmedName);
        Branch updatedBranch = branch.replaceProduct(updatedProduct);
        saveUpdatedBranch(franchise, updatedBranch);

        return updatedProduct;
    }

    @Transactional
    public List<Product> addProductsToBranch(UUID franchiseId, UUID branchId, List<Product> newProducts) {
        Franchise franchise = findFranchiseOrThrow(franchiseId);
        Branch branch = findBranchOrThrow(franchise, branchId);

        Set<String> existingNames = branch.products().stream()
                .map(product -> product.name().trim().toLowerCase())
                .collect(Collectors.toSet());

        Set<String> batchNames = new HashSet<>();
        Branch updatedBranch = branch;
        List<Product> createdProducts = new ArrayList<>(newProducts.size());

        for (Product product : newProducts) {
            String trimedName = product.name().trim();
            String normalizedName = product.name().trim().toLowerCase();

            if (!batchNames.add(normalizedName)) {
                throw new DuplicateResourceException("Duplicate product name in batch: " + trimedName);
            }
            if (existingNames.contains(normalizedName)) {
                throw new DuplicateResourceException("Product name already exists: " + trimedName);
            }

            Product newProduct = Product.create(trimedName, product.stock());
            updatedBranch = updatedBranch.addProduct(newProduct);
            createdProducts.add(newProduct);
        }

        saveUpdatedBranch(franchise, updatedBranch);
        return createdProducts;
    }
}
