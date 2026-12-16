package com.deiwmonsalve.franchisecatalog.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.deiwmonsalve.franchisecatalog.domain.exception.DuplicateResourceException;
import com.deiwmonsalve.franchisecatalog.domain.exception.ResourceNotFoundException;
import com.deiwmonsalve.franchisecatalog.domain.model.Branch;
import com.deiwmonsalve.franchisecatalog.domain.model.BranchTopProduct;
import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.domain.model.Product;
import com.deiwmonsalve.franchisecatalog.domain.repository.FranchiseRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

        assertThrows(ResourceNotFoundException.class, () -> franchiseService.addBranch(unknownId, "El Poblado"));
    }

    @Test
    void shouldAddProductToExistingBranch() {
        Branch branch = Branch.create("El Poblado");
        Franchise franchise = Franchise.create("Frisby").addBranch(branch);
        when(franchiseRepository.findById(franchise.id())).thenReturn(Optional.of(franchise));
        when(franchiseRepository.save(any(Franchise.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product createdProduct = franchiseService.addProduct(franchise.id(), branch.id(), "  Combo Chuleta  ", 25);

        assertNotNull(createdProduct.id());
        assertEquals("Combo Chuleta", createdProduct.name());
        assertEquals(25, createdProduct.stock());
    }

    @Test
    void shouldThrowNotFoundWhenAddingProductToUnknownBranch() {
        Franchise franchise = Franchise.create("Frisby");
        UUID unknownBranchId = UUID.randomUUID();
        when(franchiseRepository.findById(franchise.id())).thenReturn(Optional.of(franchise));

        assertThrows(
                ResourceNotFoundException.class,
                () -> franchiseService.addProduct(franchise.id(), unknownBranchId, "Combo Chuleta", 25));
    }

    @Test
    void shouldDeleteProductFromBranch() {
        Product product = Product.create("Combo Chuleta", 25);
        Branch branch = Branch.create("El Poblado").addProduct(product);
        Franchise franchise = Franchise.create("Frisby").addBranch(branch);
        when(franchiseRepository.findById(franchise.id())).thenReturn(Optional.of(franchise));
        when(franchiseRepository.save(any(Franchise.class))).thenAnswer(invocation -> invocation.getArgument(0));

        franchiseService.deleteProduct(franchise.id(), branch.id(), product.id());

        verify(franchiseRepository)
                .save(argThat(saved -> saved.branches().getFirst().products().isEmpty()));
    }

    @Test
    void shouldThrowNotFoundWhenDeletingUnknownProduct() {
        Branch branch = Branch.create("El Poblado");
        Franchise franchise = Franchise.create("Frisby").addBranch(branch);
        UUID unknownProductId = UUID.randomUUID();
        when(franchiseRepository.findById(franchise.id())).thenReturn(Optional.of(franchise));

        assertThrows(
                ResourceNotFoundException.class,
                () -> franchiseService.deleteProduct(franchise.id(), branch.id(), unknownProductId));
    }

    @Test
    void shouldReturnMaxStockProductPerBranch() {
        Product lowStock = Product.create("Gaseosa", 10);
        Product highStock = Product.create("Combo Chuleta", 45);
        Branch branchWithProducts =
                Branch.create("El Poblado").addProduct(lowStock).addProduct(highStock);
        Branch emptyBranch = Branch.create("Laureles");

        Franchise franchise =
                Franchise.create("Frisby").addBranch(branchWithProducts).addBranch(emptyBranch);

        when(franchiseRepository.findById(franchise.id())).thenReturn(Optional.of(franchise));

        List<BranchTopProduct> result = franchiseService.getMaxStockProductsByFranchiseId(franchise.id());

        assertEquals(1, result.size());
        assertEquals(branchWithProducts.id(), result.getFirst().branchId());
        assertEquals("El Poblado", result.getFirst().branchName());
        assertEquals(highStock.id(), result.getFirst().productId());
        assertEquals("Combo Chuleta", result.getFirst().productName());
        assertEquals(45, result.getFirst().stock());
    }

    @Test
    void shouldThrowNotFoundWhenGettingMaxStockProductsOfUnknownFranchise() {
        UUID unknownFranchiseId = UUID.randomUUID();
        when(franchiseRepository.findById(unknownFranchiseId)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> franchiseService.getMaxStockProductsByFranchiseId(unknownFranchiseId));
    }

    @Test
    void shouldThrowExceptionWhenCreatingDuplicateFranchise() {
        when(franchiseRepository.existsByNameIgnoreCase("Subway")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> franchiseService.createFranchise("  Subway  "));

        verify(franchiseRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenAddingDuplicateBranchToSameFranchise() {
        UUID franchiseId = UUID.randomUUID();
        Branch existingBranch = new Branch(UUID.randomUUID(), "Sucursal Laureles", List.of());
        Franchise franchise = new Franchise(franchiseId, "Subway", List.of(existingBranch));

        when(franchiseRepository.findById(franchiseId)).thenReturn(Optional.of(franchise));

        assertThrows(
                DuplicateResourceException.class, () -> franchiseService.addBranch(franchiseId, "sucursal laureles"));

        verify(franchiseRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenAddingDuplicateProductToSameBranch() {
        UUID franchiseId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        Product existingProduct = new Product(UUID.randomUUID(), "Whopper", 40);
        Branch branch = new Branch(branchId, "Sucursal Laureles", List.of(existingProduct));
        Franchise franchise = new Franchise(franchiseId, "Burger King", List.of(branch));

        when(franchiseRepository.findById(franchiseId)).thenReturn(Optional.of(franchise));

        assertThrows(
                DuplicateResourceException.class,
                () -> franchiseService.addProduct(franchiseId, branchId, "WHOPPER", 25));

        verify(franchiseRepository, never()).save(any());
    }

    @Test
    void shouldUpdateProductStock() {
        Product product = Product.create("Combo Chuleta", 25);
        Branch branch = Branch.create("El Poblado").addProduct(product);
        Franchise franchise = Franchise.create("Frisby").addBranch(branch);

        when(franchiseRepository.findById(franchise.id())).thenReturn(Optional.of(franchise));
        when(franchiseRepository.save(any(Franchise.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product updated = franchiseService.updateProductStock(franchise.id(), branch.id(), product.id(), 120);

        assertEquals(product.id(), updated.id());
        assertEquals("Combo Chuleta", updated.name());
        assertEquals(120, updated.stock());
    }

    @Test
    void shouldThrowNotFoundWhenUpdatingStockOfUnknownProduct() {
        Branch branch = Branch.create("El Poblado");
        Franchise franchise = Franchise.create("Frisby").addBranch(branch);

        when(franchiseRepository.findById(franchise.id())).thenReturn(Optional.of(franchise));

        assertThrows(
                ResourceNotFoundException.class,
                () -> franchiseService.updateProductStock(franchise.id(), branch.id(), UUID.randomUUID(), 50));
    }

    @Test
    void shouldThrowIllegalArgumentWhenUpdatingStockWithNegativeValue() {
        Product product = Product.create("Combo Chuleta", 25);
        Branch branch = Branch.create("El Poblado").addProduct(product);
        Franchise franchise = Franchise.create("Frisby").addBranch(branch);

        when(franchiseRepository.findById(franchise.id())).thenReturn(Optional.of(franchise));

        assertThrows(
                IllegalArgumentException.class,
                () -> franchiseService.updateProductStock(franchise.id(), branch.id(), product.id(), -1));
    }
}
