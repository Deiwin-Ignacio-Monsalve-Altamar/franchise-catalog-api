package com.deiwmonsalve.franchisecatalog.infrastructure.storage;

import com.deiwmonsalve.franchisecatalog.domain.model.Branch;
import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.domain.model.Product;
import com.deiwmonsalve.franchisecatalog.domain.repository.FranchiseRepository;
import com.deiwmonsalve.franchisecatalog.infrastructure.storage.entity.BranchEntity;
import com.deiwmonsalve.franchisecatalog.infrastructure.storage.entity.FranchiseEntity;
import com.deiwmonsalve.franchisecatalog.infrastructure.storage.entity.ProductEntity;
import com.deiwmonsalve.franchisecatalog.infrastructure.storage.jpa.SpringDataFranchiseRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Primary
public class PostgresFranchiseRepository implements FranchiseRepository {

    private final SpringDataFranchiseRepository jpaRepository;

    public PostgresFranchiseRepository(SpringDataFranchiseRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional
    public Franchise save(Franchise franchise) {
        FranchiseEntity entity = toEntity(franchise);
        FranchiseEntity saved = jpaRepository.saveAndFlush(entity);
        return toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Franchise> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    private FranchiseEntity toEntity(Franchise franchise) {
        FranchiseEntity franchiseEntity = new FranchiseEntity(franchise.id(), franchise.name());
        for (Branch branch : franchise.branches()) {
            BranchEntity branchEntity = new BranchEntity(branch.id(), branch.name());
            for (Product product : branch.products()) {
                branchEntity.addProduct(new ProductEntity(product.id(), product.name(), product.stock()));
            }
            franchiseEntity.addBranch(branchEntity);
        }
        return franchiseEntity;
    }

    private Franchise toDomain(FranchiseEntity entity) {
        return new Franchise(
                entity.getId(),
                entity.getName(),
                entity.getBranches().stream()
                        .map(branchEntity -> new Branch(
                                branchEntity.getId(),
                                branchEntity.getName(),
                                branchEntity.getProducts().stream()
                                        .map(p -> new Product(p.getId(), p.getName(), p.getStock()))
                                        .toList()))
                        .toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameIgnoreCase(String name) {
        return jpaRepository.existsByNameIgnoreCase(name.trim());
    }
}
