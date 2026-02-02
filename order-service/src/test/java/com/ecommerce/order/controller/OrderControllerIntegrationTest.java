package com.ecommerce.order.controller;

import com.ecommerce.order.client.InventoryClient;
import com.ecommerce.order.dto.InventoryResponse;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.repository.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @MockBean
    private InventoryClient inventoryClient;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
    }

    @Test
    void testPlaceOrder_Success() throws Exception {
        OrderRequest request = OrderRequest.builder()
            .productId(1002L)
            .quantity(3)
            .build();

        List<InventoryResponse.BatchInfo> batches = Arrays.asList(
            InventoryResponse.BatchInfo.builder()
                .batchId(3L)
                .quantity(10)
                .expiryDate(LocalDate.of(2026, 5, 31))
                .build()
        );

        InventoryResponse inventoryResponse = InventoryResponse.builder()
            .productId(1002L)
            .productName("Smartphone")
            .batches(batches)
            .build();

        when(inventoryClient.checkAvailability(1002L, 3)).thenReturn(true);
        when(inventoryClient.getInventory(1002L)).thenReturn(inventoryResponse);
        when(inventoryClient.updateInventory(any())).thenReturn(true);

        mockMvc.perform(post("/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.productId").value(1002))
            .andExpect(jsonPath("$.productName").value("Smartphone"))
            .andExpect(jsonPath("$.quantity").value(3))
            .andExpect(jsonPath("$.status").value("PLACED"));
    }

    @Test
    void testPlaceOrder_InsufficientInventory() throws Exception {
        OrderRequest request = OrderRequest.builder()
            .productId(1002L)
            .quantity(1000)
            .build();

        when(inventoryClient.checkAvailability(1002L, 1000)).thenReturn(false);

        mockMvc.perform(post("/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAILED"))
            .andExpect(jsonPath("$.message").value("Insufficient inventory available"));
    }
}
