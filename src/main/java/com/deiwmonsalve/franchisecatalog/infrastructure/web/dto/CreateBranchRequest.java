package com.deiwmonsalve.franchisecatalog.infrastructure.web.dto;

/**
 * Request payload to add a new branch to a franchise.
 *
 * @param name commercial name of the branch
 */
public record CreateBranchRequest(String name) {}
