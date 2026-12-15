package com.deiwmonsalve.franchisecatalog.infrastructure.web.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.deiwmonsalve.franchisecatalog.application.service.FranchiseService;
import com.deiwmonsalve.franchisecatalog.domain.model.Franchise;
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
}
