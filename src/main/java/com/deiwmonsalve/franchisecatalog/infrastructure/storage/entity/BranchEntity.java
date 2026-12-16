package com.deiwmonsalve.franchisecatalog.infrastructure.storage.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "branches",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_branch_franchise_name",
                    columnNames = {"franchise_id", "name"})
        })
@Getter
@Setter
@NoArgsConstructor
public class BranchEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "franchise_id", nullable = false)
    private FranchiseEntity franchise;

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductEntity> products = new LinkedHashSet<>();

    public BranchEntity(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public void addProduct(ProductEntity product) {
        product.setBranch(this);
        this.products.add(product);
    }
}
