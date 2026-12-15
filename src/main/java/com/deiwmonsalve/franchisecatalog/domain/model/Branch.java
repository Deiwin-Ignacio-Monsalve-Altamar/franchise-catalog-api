package com.deiwmonsalve.franchisecatalog.domain.model;

import java.util.List;
import java.util.UUID;

public record Branch(UUID id, String name, List<Product> products) {}
