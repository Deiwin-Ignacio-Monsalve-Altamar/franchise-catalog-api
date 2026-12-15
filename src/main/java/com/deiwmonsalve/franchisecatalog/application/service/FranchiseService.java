package com.deiwmonsalve.franchisecatalog.application.service;

import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.domain.repository.FranchiseRepository;
import org.springframework.stereotype.Service;

@Service
public class FranchiseService {
    private final FranchiseRepository franchiseRepository;

    public FranchiseService(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Franchise createFranchise(String name) {
        Franchise franchise = Franchise.create(name);
        return franchiseRepository.save(franchise);
    }
}
