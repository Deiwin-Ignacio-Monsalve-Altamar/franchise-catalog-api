package com.deiwmonsalve.franchisecatalog.application.service;

import com.deiwmonsalve.franchisecatalog.domain.model.Branch;
import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.domain.model.Product;
import com.deiwmonsalve.franchisecatalog.domain.repository.FranchiseRepository;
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
        return franchiseRepository.save(Franchise.create(name));
    }

    public Branch addBranch(UUID franchiseId, String branchName) {
        Franchise franchise = franchiseRepository
                .findById(franchiseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Franchise not found"));

        Branch newBranch = Branch.create(branchName);
        Franchise updatedFranchise = franchise.addBranch(newBranch);
        franchiseRepository.save(updatedFranchise);

        return newBranch;
    }

    public Product addProduct(UUID franchiseId, UUID branchId, String productName, int stock) {
        Franchise franchise = franchiseRepository
                .findById(franchiseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Franchise not found"));

        Branch branch = franchise.branches().stream()
                .filter(b -> b.id().equals(branchId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found"));

        Product newProduct = Product.create(productName, stock);
        Branch updatedBranch = branch.addProduct(newProduct);
        Franchise updatedFranchise = franchise.replaceBranch(updatedBranch);
        franchiseRepository.save(updatedFranchise);

        return newProduct;
    }
}
