package com.deiwmonsalve.franchisecatalog.infrastructure.storage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "products",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_product_branch_name",
                        columnNames = {"branch_id", "name"}))
@Getter
@Setter
@NoArgsConstructor
public class ProductEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private int stock;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private BranchEntity branch;

    public ProductEntity(UUID id, String name, int stock) {
        this.id = id;
        this.name = name;
        this.stock = stock;
    }
}
