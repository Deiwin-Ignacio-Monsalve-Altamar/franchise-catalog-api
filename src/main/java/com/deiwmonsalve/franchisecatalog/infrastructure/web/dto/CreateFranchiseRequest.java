package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

/**
 * Request payload to create a new franchise.
 *
 * @param name name of the franchise
 */
public record CreateFranchiseRequest(String name) {}
