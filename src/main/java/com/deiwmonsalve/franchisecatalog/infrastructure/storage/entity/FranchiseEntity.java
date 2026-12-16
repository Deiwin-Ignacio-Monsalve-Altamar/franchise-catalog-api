package com.deiwmonsalve.franchisecatalog.infrastructure.storage.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "franchises")
@Getter
@Setter
@NoArgsConstructor
public class FranchiseEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100, unique = true)
    private String name;

    @OneToMany(mappedBy = "franchise", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<BranchEntity> branches = new LinkedHashSet<>();

    public FranchiseEntity(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public void addBranch(BranchEntity branch) {
        branches.add(branch);
        branch.setFranchise(this);
    }
}
