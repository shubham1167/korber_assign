package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.InventoryUpdateRequest;
import com.ecommerce.inventory.dto.InventoryUpdateResponse;
import com.ecommerce.inventory.factory.InventoryHandler;
import com.ecommerce.inventory.factory.InventoryHandlerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryHandlerFactory handlerFactory;

    @Mock
    private InventoryHandler inventoryHandler;

    @InjectMocks
    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        when(handlerFactory.getDefaultHandler()).thenReturn(inventoryHandler);
    }

    @Test
    void testGetProductInventory_Success() {
        Long productId = 1001L;
        List<InventoryResponse.BatchInfo> batches = Arrays.asList(
            InventoryResponse.BatchInfo.builder()
                .batchId(1L)
                .quantity(50)
                .expiryDate(LocalDate.of(2026, 6, 25))
                .build()
        );

        InventoryResponse expectedResponse = InventoryResponse.builder()
            .productId(productId)
            .productName("Laptop")
            .batches(batches)
            .build();

        when(inventoryHandler.getInventory(productId)).thenReturn(expectedResponse);

        InventoryResponse actualResponse = inventoryService.getProductInventory(productId);

        assertNotNull(actualResponse);
        assertEquals(productId, actualResponse.getProductId());
        assertEquals("Laptop", actualResponse.getProductName());
        verify(inventoryHandler, times(1)).getInventory(productId);
    }

    @Test
    void testUpdateInventory_Success() {
        InventoryUpdateRequest request = InventoryUpdateRequest.builder()
            .productId(1001L)
            .quantity(20)
            .build();

        InventoryUpdateResponse expectedResponse = InventoryUpdateResponse.builder()
            .success(true)
            .message("Inventory updated successfully")
            .updatedBatchIds(Arrays.asList(1L))
            .build();

        when(inventoryHandler.updateInventory(any(InventoryUpdateRequest.class)))
            .thenReturn(expectedResponse);

        InventoryUpdateResponse actualResponse = inventoryService.updateInventory(request);

        assertNotNull(actualResponse);
        assertTrue(actualResponse.isSuccess());
        verify(inventoryHandler, times(1)).updateInventory(request);
    }

    @Test
    void testCheckProductAvailability_Available() {
        Long productId = 1001L;
        Integer quantity = 50;

        when(inventoryHandler.checkAvailability(productId, quantity)).thenReturn(true);

        boolean isAvailable = inventoryService.checkProductAvailability(productId, quantity);

        assertTrue(isAvailable);
        verify(inventoryHandler, times(1)).checkAvailability(productId, quantity);
    }
}
