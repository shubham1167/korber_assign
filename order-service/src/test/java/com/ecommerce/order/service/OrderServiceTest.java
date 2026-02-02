package com.ecommerce.order.service;

import com.ecommerce.order.client.InventoryClient;
import com.ecommerce.order.dto.*;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.repository.OrderRepository;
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
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private InventoryClient inventoryClient;

    @InjectMocks
    private OrderService orderService;

    @Test
    void testPlaceOrder_Success() {
        OrderRequest request = OrderRequest.builder()
            .productId(1002L)
            .quantity(5)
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

        Order savedOrder = Order.builder()
            .orderId(101L)
            .productId(1002L)
            .productName("Smartphone")
            .quantity(5)
            .status(Order.OrderStatus.PLACED)
            .orderDate(LocalDate.now())
            .reservedBatchIds("3")
            .build();

        when(inventoryClient.checkAvailability(1002L, 5)).thenReturn(true);
        when(inventoryClient.getInventory(1002L)).thenReturn(inventoryResponse);
        when(inventoryClient.updateInventory(any(InventoryUpdateRequest.class))).thenReturn(true);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.placeOrder(request);

        assertNotNull(response);
        assertEquals(101L, response.getOrderId());
        assertEquals(1002L, response.getProductId());
        assertEquals("Smartphone", response.getProductName());
        assertEquals(5, response.getQuantity());
        assertEquals("PLACED", response.getStatus());
        
        verify(inventoryClient, times(1)).checkAvailability(1002L, 5);
        verify(inventoryClient, times(1)).getInventory(1002L);
        verify(inventoryClient, times(1)).updateInventory(any(InventoryUpdateRequest.class));
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testPlaceOrder_InsufficientInventory() {
        OrderRequest request = OrderRequest.builder()
            .productId(1002L)
            .quantity(1000)
            .build();

        when(inventoryClient.checkAvailability(1002L, 1000)).thenReturn(false);

        OrderResponse response = orderService.placeOrder(request);

        assertNotNull(response);
        assertEquals("FAILED", response.getStatus());
        assertEquals("Insufficient inventory available", response.getMessage());
        
        verify(inventoryClient, times(1)).checkAvailability(1002L, 1000);
        verify(inventoryClient, never()).getInventory(any());
        verify(orderRepository, never()).save(any(Order.class));
    }
}
