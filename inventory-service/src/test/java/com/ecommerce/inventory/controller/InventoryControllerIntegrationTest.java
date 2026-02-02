package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.dto.InventoryUpdateRequest;
import com.ecommerce.inventory.model.InventoryBatch;
import com.ecommerce.inventory.repository.InventoryBatchRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InventoryBatchRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        
        repository.save(new InventoryBatch(null, 1001L, "Laptop", 50, LocalDate.of(2026, 6, 25)));
        repository.save(new InventoryBatch(null, 1002L, "Smartphone", 40, LocalDate.of(2026, 5, 31)));
    }

    @Test
    void testGetInventory_Success() throws Exception {
        mockMvc.perform(get("/inventory/1001"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.productId").value(1001))
            .andExpect(jsonPath("$.productName").value("Laptop"))
            .andExpect(jsonPath("$.batches").isArray());
    }

    @Test
    void testGetInventory_NotFound() throws Exception {
        mockMvc.perform(get("/inventory/9999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateInventory_Success() throws Exception {
        InventoryUpdateRequest request = InventoryUpdateRequest.builder()
            .productId(1001L)
            .quantity(20)
            .build();

        mockMvc.perform(post("/inventory/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void testCheckAvailability_Available() throws Exception {
        mockMvc.perform(get("/inventory/check/1001/50"))
            .andExpect(status().isOk())
            .andExpect(content().string("true"));
    }
}
