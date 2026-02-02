package com.ecommerce.order.service;

import com.ecommerce.order.client.InventoryClient;
import com.ecommerce.order.dto.*;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        log.info("Processing order for product {} with quantity {}", 
                request.getProductId(), request.getQuantity());

        boolean available = inventoryClient.checkAvailability(
                request.getProductId(), request.getQuantity());

        if (!available) {
            log.warn("Insufficient inventory for product {}", request.getProductId());
            return OrderResponse.builder()
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .status("FAILED")
                    .message("Insufficient inventory available")
                    .build();
        }

        InventoryResponse inventoryResponse = inventoryClient.getInventory(request.getProductId());
        
        if (inventoryResponse == null || inventoryResponse.getBatches().isEmpty()) {
            log.error("Could not fetch inventory details for product {}", request.getProductId());
            return OrderResponse.builder()
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .status("FAILED")
                    .message("Could not fetch inventory details")
                    .build();
        }

        List<Long> batchIds = calculateBatchAllocation(
                inventoryResponse.getBatches(), request.getQuantity());

        InventoryUpdateRequest updateRequest = InventoryUpdateRequest.builder()
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .batchIds(batchIds)
                .build();

        boolean updateSuccess = inventoryClient.updateInventory(updateRequest);

        if (!updateSuccess) {
            log.error("Failed to update inventory for product {}", request.getProductId());
            return OrderResponse.builder()
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .status("FAILED")
                    .message("Failed to update inventory")
                    .build();
        }

        Order order = Order.builder()
                .productId(request.getProductId())
                .productName(inventoryResponse.getProductName())
                .quantity(request.getQuantity())
                .status(Order.OrderStatus.PLACED)
                .orderDate(LocalDate.now())
                .reservedBatchIds(batchIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(",")))
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("Order {} placed successfully for product {}", 
                savedOrder.getOrderId(), request.getProductId());

        return OrderResponse.builder()
                .orderId(savedOrder.getOrderId())
                .productId(savedOrder.getProductId())
                .productName(savedOrder.getProductName())
                .quantity(savedOrder.getQuantity())
                .status(savedOrder.getStatus().name())
                .reservedFromBatchIds(batchIds)
                .message("Order placed. Inventory reserved.")
                .build();
    }

    private List<Long> calculateBatchAllocation(
            List<InventoryResponse.BatchInfo> batches, Integer requestedQuantity) {
        
        List<Long> allocatedBatchIds = new ArrayList<>();
        int remaining = requestedQuantity;

        for (InventoryResponse.BatchInfo batch : batches) {
            if (remaining <= 0) break;

            if (batch.getQuantity() > 0) {
                allocatedBatchIds.add(batch.getBatchId());
                remaining -= Math.min(batch.getQuantity(), remaining);
            }
        }

        return allocatedBatchIds;
    }
}
