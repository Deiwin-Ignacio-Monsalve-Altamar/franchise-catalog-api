package com.deiwmonsalve.franchisecatalog.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.deiwmonsalve.franchisecatalog.domain.model.Branch;
import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.domain.repository.FranchiseRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class FranchiseServiceTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private FranchiseService franchiseService;

    @Test
    void shouldCreateFranchiseSuccessfully() {
        when(franchiseRepository.save(any(Franchise.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Franchise result = franchiseService.createFranchise("  Frisby  ");

        assertNotNull(result.id());
        assertEquals("Frisby", result.name());
    }

    @Test
    void shouldAddBranchToExistingFranchise() {
        Franchise existingFranchise = Franchise.create("Frisby");
        when(franchiseRepository.findById(existingFranchise.id())).thenReturn(Optional.of(existingFranchise));
        when(franchiseRepository.save(any(Franchise.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Branch createdBranch = franchiseService.addBranch(existingFranchise.id(), "  El Poblado  ");

        assertNotNull(createdBranch.id());
        assertEquals("El Poblado", createdBranch.name());
    }

    @Test
    void shouldThrowNotFoundWhenFranchiseDoesNotExist() {
        UUID unknownId = UUID.randomUUID();
        when(franchiseRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> franchiseService.addBranch(unknownId, "El Poblado"));
    }
}
