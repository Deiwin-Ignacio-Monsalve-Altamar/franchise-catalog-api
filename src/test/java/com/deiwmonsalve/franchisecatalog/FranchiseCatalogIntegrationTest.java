package com.deiwmonsalve.franchisecatalog;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class FranchiseCatalogIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0");

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    FranchiseCatalogIntegrationTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @Test
    void shouldRunFlywayPersistFlowAndRollbackBatchOnDuplicate() throws Exception {
        MvcResult franchiseResult = mockMvc.perform(
                        post("/api/v1/franchises")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                { "name": "Frisby TC" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.result.name").value("Frisby TC"))
                .andReturn();

        String franchiseId = readResultId(franchiseResult);

        MvcResult branchResult = mockMvc.perform(
                        post("/api/v1/franchises/{franchiseId}/branches", franchiseId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                { "name": "Sede Laureles" }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String branchId = readResultId(branchResult);

        mockMvc.perform(
                        post("/api/v1/franchises/{franchiseId}/branches/{branchId}/products", franchiseId, branchId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                { "name": "Gaseosa", "stock": 50 }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(
                        post(
                                        "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/batch",
                                        franchiseId,
                                        branchId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {
                                  "products": [
                                    { "name": "Ensalada", "stock": 999 },
                                    { "name": "GASEOSA", "stock": 10 }
                                  ]
                                }
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/franchises/{franchiseId}/max-stock-products", franchiseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result[0].product.name").value("Gaseosa"))
                .andExpect(jsonPath("$.result[0].product.stock").value(50));
    }

    private String readResultId(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("result").path("id").asText();
    }
}
