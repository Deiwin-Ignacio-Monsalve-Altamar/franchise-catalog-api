package com.deiwmonsalve.franchisecatalog.infrastructure.web.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.deiwmonsalve.franchisecatalog.application.service.FranchiseService;
import com.deiwmonsalve.franchisecatalog.infrastructure.storage.InMemoryFranchiseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(FranchiseController.class)
@Import({FranchiseService.class, InMemoryFranchiseRepository.class})
class FranchiseControllerTest {

    @Autowired
    private MockMvc mockMvc;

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
}
