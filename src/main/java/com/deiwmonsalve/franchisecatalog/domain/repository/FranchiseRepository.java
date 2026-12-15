package com.deiwmonsalve.franchisecatalog.domain.repository;

import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;

public interface FranchiseRepository {
    Franchise save(Franchise franchise);
}
