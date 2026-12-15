package com.deiwmonsalve.franchisecatalog.infrastructure.web.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.deiwmonsalve.franchisecatalog.application.service.FranchiseService;
import com.deiwmonsalve.franchisecatalog.domain.model.Branch;
import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.domain.model.Product;
import com.deiwmonsalve.franchisecatalog.domain.repository.FranchiseRepository;
import com.deiwmonsalve.franchisecatalog.infrastructure.storage.InMemoryFranchiseRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class FranchiseControllerTest {

    private MockMvc mockMvc;
    private FranchiseRepository franchiseRepository;

    @BeforeEach
    void setUp() {
        franchiseRepository = new InMemoryFranchiseRepository();
        FranchiseService franchiseService = new FranchiseService(franchiseRepository);
        FranchiseController controller = new FranchiseController(franchiseService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void shouldCreateFranchise() throws Exception {
        mockMvc.perform(
                        post("/api/v1/franchises")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "Frisby"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Frisby"));
    }

    @Test
    void shouldAddBranchToFranchise() throws Exception {
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby"));

        mockMvc.perform(
                        post("/api/v1/franchises/{franchiseId}/branches", saved.id())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "El Poblado"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("El Poblado"));
    }

    @Test
    void shouldReturnNotFoundWhenAddingBranchToUnknownFranchise() throws Exception {
        mockMvc.perform(
                        post("/api/v1/franchises/{franchiseId}/branches", UUID.randomUUID())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "El Poblado"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldAddProductToBranch() throws Exception {
        Branch branch = Branch.create("El Poblado");
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(
                        post("/api/v1/franchises/{franchiseId}/branches/{branchId}/products", saved.id(), branch.id())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "Combo Chuleta", "stock": 25}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Combo Chuleta"))
                .andExpect(jsonPath("$.stock").value(25));
    }

    @Test
    void shouldReturnNotFoundWhenAddingProductToUnknownBranch() throws Exception {
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby"));

        mockMvc.perform(
                        post(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products",
                                        saved.id(),
                                        UUID.randomUUID())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "Combo Chuleta", "stock": 25}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteProductFromBranch() throws Exception {
        Product product = Product.create("Combo Chuleta", 25);
        Branch branch = Branch.create("El Poblado").addProduct(product);
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(delete(
                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}",
                        saved.id(),
                        branch.id(),
                        product.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Product deleted successfully"));
    }

    @Test
    void shouldReturnMaxStockProductPerBranch() throws Exception {
        Branch branchOne = Branch.create("El Poblado")
                .addProduct(Product.create("Gaseosa", 10))
                .addProduct(Product.create("Combo Chuleta", 45));
        Branch branchTwo = Branch.create("Laureles")
                .addProduct(Product.create("Papas", 80))
                .addProduct(Product.create("Pollo Entero", 30));

        Franchise saved = franchiseRepository.save(
                Franchise.create("Frisby").addBranch(branchOne).addBranch(branchTwo));

        mockMvc.perform(get("/api/v1/franchises/{franchiseId}/max-stock-products", saved.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].branchName").value("El Poblado"))
                .andExpect(jsonPath("$[0].productName").value("Combo Chuleta"))
                .andExpect(jsonPath("$[0].stock").value(45))
                .andExpect(jsonPath("$[1].branchName").value("Laureles"))
                .andExpect(jsonPath("$[1].productName").value("Papas"))
                .andExpect(jsonPath("$[1].stock").value(80));
    }

    @Test
    void shouldReturnNotFoundWhenGettingMaxStockProductsOfUnknownFranchise() throws Exception {
        mockMvc.perform(get("/api/v1/franchises/{franchiseId}/max-stock-products", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
