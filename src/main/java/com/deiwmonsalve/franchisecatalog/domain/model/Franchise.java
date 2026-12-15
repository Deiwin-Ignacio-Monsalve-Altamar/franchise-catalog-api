package com.deiwmonsalve.franchisecatalog.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record Franchise(UUID id, String name, List<Branch> branches) {

    public static Franchise create(String name) {
        return new Franchise(UUID.randomUUID(), name.trim(), List.of());
    }

    public Franchise addBranch(Branch branch) {
        List<Branch> updatedBranches = new ArrayList<>(this.branches);
        updatedBranches.add(branch);
        return new Franchise(this.id, this.name, List.copyOf(updatedBranches));
    }
}
