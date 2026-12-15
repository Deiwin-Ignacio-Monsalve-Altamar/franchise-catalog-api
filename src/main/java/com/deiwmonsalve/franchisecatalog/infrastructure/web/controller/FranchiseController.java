package com.deiwmonsalve.franchisecatalog.infrastructure.web.controller;

import com.deiwmonsalve.franchisecatalog.application.service.FranchiseService;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.BranchResponse;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.CreateBranchRequest;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.CreateFranchiseRequest;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.dto.FranchiseResponse;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/franchises")
public class FranchiseController {

    private final FranchiseService franchiseService;

    public FranchiseController(FranchiseService franchiseService) {
        this.franchiseService = franchiseService;
    }

    /**
     * Registers a new franchise in the catalog.
     *
     * @param request payload that contains the franchise name
     * @return the newly created franchise with its generated identifier
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FranchiseResponse createFranchise(@RequestBody CreateFranchiseRequest request) {
        return FranchiseResponse.fromDomain(franchiseService.createFranchise(request.name()));
    }

    /**
     * Adds a new branch to an existing franchise.
     *
     * @param franchiseId unique identifier of the parent franchise
     * @param request payload containing the branch name
     * @return the newly created branch with its generated identifier
     */
    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public BranchResponse addBranch(@PathVariable UUID franchiseId, @RequestBody CreateBranchRequest request) {
        return BranchResponse.fromDomain(franchiseService.addBranch(franchiseId, request.name()));
    }
}
