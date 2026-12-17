package com.deiwmonsalve.franchisecatalog.infrastructure.web.controller;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.deiwmonsalve.franchisecatalog.application.service.FranchiseService;
import com.deiwmonsalve.franchisecatalog.domain.model.Branch;
import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
import com.deiwmonsalve.franchisecatalog.domain.model.Product;
import com.deiwmonsalve.franchisecatalog.domain.repository.FranchiseRepository;
import com.deiwmonsalve.franchisecatalog.infrastructure.storage.InMemoryFranchiseRepository;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.exception.GlobalExceptionHandler;
import com.deiwmonsalve.franchisecatalog.infrastructure.web.id.ResourceIdCodec;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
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

        ObjectMapper objectMapper = new ObjectMapper().setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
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
                .andExpect(jsonPath("$.result.id").value(startsWith("FR_")))
                .andExpect(jsonPath("$.result.name").value("Frisby"));
    }

    @Test
    void shouldReturnConflictWhenCreatingDuplicateFranchise() throws Exception {
        franchiseRepository.save(Franchise.create("Frisby"));

        mockMvc.perform(
                        post("/api/v1/franchises")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "  frisby  "}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldAddBranchToFranchise() throws Exception {
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby"));

        mockMvc.perform(
                        post("/api/v1/franchises/{franchiseId}/branches", ResourceIdCodec.encodeFranchiseId(saved.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "El Poblado"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.result.id").value(startsWith("BR_")))
                .andExpect(jsonPath("$.result.name").value("El Poblado"));
    }

    @Test
    void shouldReturnConflictWhenAddingDuplicateBranchToFranchise() throws Exception {
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(Branch.create("El Poblado")));

        mockMvc.perform(
                        post("/api/v1/franchises/{franchiseId}/branches", ResourceIdCodec.encodeFranchiseId(saved.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "el poblado"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnNotFoundWhenAddingBranchToUnknownFranchise() throws Exception {
        mockMvc.perform(
                        post(
                                        "/api/v1/franchises/{franchiseId}/branches",
                                        ResourceIdCodec.encodeFranchiseId(UUID.randomUUID()))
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
                        post(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(branch.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "Combo Chuleta", "stock": 25}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.result.id").value(startsWith("PR_")))
                .andExpect(jsonPath("$.result.name").value("Combo Chuleta"))
                .andExpect(jsonPath("$.result.stock").value(25));
    }

    @Test
    void shouldReturnConflictWhenAddingDuplicateProductToBranch() throws Exception {
        Branch branch = Branch.create("El Poblado").addProduct(Product.create("Combo Chuleta", 25));
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(
                        post(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(branch.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "COMBO CHULETA", "stock": 10}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnNotFoundWhenAddingProductToUnknownBranch() throws Exception {
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby"));

        mockMvc.perform(
                        post(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(UUID.randomUUID()))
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
        String encodedProductId = ResourceIdCodec.encodeProductId(product.id());

        mockMvc.perform(delete(
                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}",
                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                        ResourceIdCodec.encodeBranchId(branch.id()),
                        encodedProductId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.id").value(encodedProductId))
                .andExpect(jsonPath("$.result.message").value("Product deleted successfully"));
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

        mockMvc.perform(get(
                        "/api/v1/franchises/{franchiseId}/max-stock-products",
                        ResourceIdCodec.encodeFranchiseId(saved.id())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.length()").value(2))
                .andExpect(jsonPath("$.result[0].branch.id").value(ResourceIdCodec.encodeBranchId(branchOne.id())))
                .andExpect(jsonPath("$.result[0].branch.name").value("El Poblado"))
                .andExpect(jsonPath("$.result[0].product.id").value(startsWith("PR_")))
                .andExpect(jsonPath("$.result[0].product.name").value("Combo Chuleta"))
                .andExpect(jsonPath("$.result[0].product.stock").value(45))
                .andExpect(jsonPath("$.result[1].branch.id").value(ResourceIdCodec.encodeBranchId(branchTwo.id())))
                .andExpect(jsonPath("$.result[1].branch.name").value("Laureles"))
                .andExpect(jsonPath("$.result[1].product.id").value(startsWith("PR_")))
                .andExpect(jsonPath("$.result[1].product.name").value("Papas"))
                .andExpect(jsonPath("$.result[1].product.stock").value(80));
    }

    @Test
    void shouldReturnNotFoundWhenGettingMaxStockProductsOfUnknownFranchise() throws Exception {
        mockMvc.perform(get(
                        "/api/v1/franchises/{franchiseId}/max-stock-products",
                        ResourceIdCodec.encodeFranchiseId(UUID.randomUUID())))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectWhenResourceIdPrefixIsInvalid() throws Exception {
        String invalidFranchiseId = ResourceIdCodec.encodeBranchId(UUID.randomUUID());

        mockMvc.perform(get("/api/v1/franchises/{franchiseId}/max-stock-products", invalidFranchiseId))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateProductStock() throws Exception {
        Product product = Product.create("Combo Chuleta", 25);
        Branch branch = Branch.create("El Poblado").addProduct(product);
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));
        String encodedProductId = ResourceIdCodec.encodeProductId(product.id());

        mockMvc.perform(patch(
                                "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock",
                                ResourceIdCodec.encodeFranchiseId(saved.id()),
                                ResourceIdCodec.encodeBranchId(branch.id()),
                                encodedProductId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"stock": 120}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.id").value(encodedProductId))
                .andExpect(jsonPath("$.result.name").value("Combo Chuleta"))
                .andExpect(jsonPath("$.result.stock").value(120))
                .andExpect(jsonPath("$.result.message").value("Product stock updated successfully"));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingProductStockWithNegativeValue() throws Exception {
        Product product = Product.create("Combo Chuleta", 25);
        Branch branch = Branch.create("El Poblado").addProduct(product);
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(patch(
                                "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock",
                                ResourceIdCodec.encodeFranchiseId(saved.id()),
                                ResourceIdCodec.encodeBranchId(branch.id()),
                                ResourceIdCodec.encodeProductId(product.id()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"stock": -5}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingStockOfUnknownProduct() throws Exception {
        Branch branch = Branch.create("El Poblado");
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(patch(
                                "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock",
                                ResourceIdCodec.encodeFranchiseId(saved.id()),
                                ResourceIdCodec.encodeBranchId(branch.id()),
                                ResourceIdCodec.encodeProductId(UUID.randomUUID()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"stock": 50}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateBranchName() throws Exception {
        Branch branch = Branch.create("El Poblado");
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));
        String encodedFranchiseId = ResourceIdCodec.encodeFranchiseId(saved.id());
        String encodedBranchId = ResourceIdCodec.encodeBranchId(branch.id());

        mockMvc.perform(
                        patch(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/name",
                                        encodedFranchiseId,
                                        encodedBranchId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "Sede Laureles"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.id").value(encodedBranchId))
                .andExpect(jsonPath("$.result.name").value("Sede Laureles"));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingBranchNameWithBlankValue() throws Exception {
        Branch branch = Branch.create("El Poblado");
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(
                        patch(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/name",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(branch.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "   "}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnConflictWhenUpdatingBranchNameToDuplicate() throws Exception {
        Branch branchOne = Branch.create("El Poblado");
        Branch branchTwo = Branch.create("Laureles");
        Franchise saved = franchiseRepository.save(
                Franchise.create("Frisby").addBranch(branchOne).addBranch(branchTwo));

        mockMvc.perform(
                        patch(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/name",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(branchOne.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "laureles"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNameOfUnknownBranch() throws Exception {
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby"));

        mockMvc.perform(
                        patch(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/name",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(UUID.randomUUID()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "Sede Laureles"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateProductName() throws Exception {
        Product product = Product.create("Combo Chuleta", 25);
        Branch branch = Branch.create("El Poblado").addProduct(product);
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));
        String encodedFranchiseId = ResourceIdCodec.encodeFranchiseId(saved.id());
        String encodedBranchId = ResourceIdCodec.encodeBranchId(branch.id());
        String encodedProductId = ResourceIdCodec.encodeProductId(product.id());

        mockMvc.perform(
                        patch(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name",
                                        encodedFranchiseId,
                                        encodedBranchId,
                                        encodedProductId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "Combo Especial"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.id").value(encodedProductId))
                .andExpect(jsonPath("$.result.name").value("Combo Especial"))
                .andExpect(jsonPath("$.result.stock").value(25));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingProductNameWithBlankValue() throws Exception {
        Product product = Product.create("Combo Chuleta", 25);
        Branch branch = Branch.create("El Poblado").addProduct(product);
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(
                        patch(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(branch.id()),
                                        ResourceIdCodec.encodeProductId(product.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "   "}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnConflictWhenUpdatingProductNameToDuplicate() throws Exception {
        Product productOne = Product.create("Combo Chuleta", 25);
        Product productTwo = Product.create("Gaseosa", 10);
        Branch branch = Branch.create("El Poblado").addProduct(productOne).addProduct(productTwo);
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(
                        patch(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(branch.id()),
                                        ResourceIdCodec.encodeProductId(productOne.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "gaseosa"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNameOfUnknownProduct() throws Exception {
        Branch branch = Branch.create("El Poblado");
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(
                        patch(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(branch.id()),
                                        ResourceIdCodec.encodeProductId(UUID.randomUUID()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"name": "Combo Especial"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldAddProductsBatchToBranch() throws Exception {
        Branch branch = Branch.create("El Poblado");
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(
                        post(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/batch",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(branch.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {
                                  "products": [
                                    {"name": "Combo Chuleta", "stock": 25},
                                    {"name": "Gaseosa", "stock": 100}
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.result.length()").value(2))
                .andExpect(jsonPath("$.result[0].id").value(startsWith("PR_")))
                .andExpect(jsonPath("$.result[0].name").value("Combo Chuleta"))
                .andExpect(jsonPath("$.result[0].stock").value(25))
                .andExpect(jsonPath("$.result[1].name").value("Gaseosa"))
                .andExpect(jsonPath("$.result[1].stock").value(100));
    }

    @Test
    void shouldReturnBadRequestWhenBatchProductsListIsEmpty() throws Exception {
        Branch branch = Branch.create("El Poblado");
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(
                        post(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/batch",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(branch.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"products": []}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnConflictWhenBatchContainsDuplicateNames() throws Exception {
        Branch branch = Branch.create("El Poblado");
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(
                        post(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/batch",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(branch.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {
                                  "products": [
                                    {"name": "Gaseosa", "stock": 10},
                                    {"name": "gaseosa", "stock": 20}
                                  ]
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnConflictWhenBatchContainsExistingProductName() throws Exception {
        Branch branch = Branch.create("El Poblado").addProduct(Product.create("Gaseosa", 10));
        Franchise saved = franchiseRepository.save(Franchise.create("Frisby").addBranch(branch));

        mockMvc.perform(
                        post(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/batch",
                                        ResourceIdCodec.encodeFranchiseId(saved.id()),
                                        ResourceIdCodec.encodeBranchId(branch.id()))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {
                                  "products": [
                                    {"name": "Combo Chuleta", "stock": 25},
                                    {"name": "GASEOSA", "stock": 50}
                                  ]
                                }
                                """))
                .andExpect(status().isConflict());
    }
}
