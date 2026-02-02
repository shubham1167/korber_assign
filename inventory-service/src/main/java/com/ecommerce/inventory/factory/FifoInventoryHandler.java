package com.ecommerce.inventory.factory;

import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.InventoryUpdateRequest;
import com.ecommerce.inventory.dto.InventoryUpdateResponse;
import com.ecommerce.inventory.model.InventoryBatch;
import com.ecommerce.inventory.repository.InventoryBatchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component("fifoHandler")
@RequiredArgsConstructor
public class FifoInventoryHandler implements InventoryHandler {

    private final InventoryBatchRepository repository;

    @Override
    public InventoryResponse getInventory(Long productId) {
        log.info("Fetching inventory for product: {}", productId);
        
        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(productId);
        
        if (batches.isEmpty()) {
            log.warn("No inventory found for product: {}", productId);
            return InventoryResponse.builder()
                    .productId(productId)
                    .batches(new ArrayList<>())
                    .build();
        }

        String productName = batches.get(0).getProductName();
        
        List<InventoryResponse.BatchInfo> batchInfos = batches.stream()
                .map(batch -> InventoryResponse.BatchInfo.builder()
                        .batchId(batch.getBatchId())
                        .quantity(batch.getQuantity())
                        .expiryDate(batch.getExpiryDate())
                        .build())
                .collect(Collectors.toList());

        return InventoryResponse.builder()
                .productId(productId)
                .productName(productName)
                .batches(batchInfos)
                .build();
    }

    @Override
    public InventoryUpdateResponse updateInventory(InventoryUpdateRequest request) {
        log.info("Updating inventory for product {} with quantity {}", 
                request.getProductId(), request.getQuantity());

        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(
                request.getProductId());

        if (batches.isEmpty()) {
            return InventoryUpdateResponse.builder()
                    .success(false)
                    .message("Product not found in inventory")
                    .build();
        }

        int remainingQuantity = request.getQuantity();
        List<Long> updatedBatchIds = new ArrayList<>();

        for (InventoryBatch batch : batches) {
            if (remainingQuantity <= 0) break;

            if (batch.getQuantity() > 0) {
                int toReduce = Math.min(batch.getQuantity(), remainingQuantity);
                batch.reduceQuantity(toReduce);
                repository.save(batch);
                updatedBatchIds.add(batch.getBatchId());
                remainingQuantity -= toReduce;
                
                log.debug("Reduced {} units from batch {}, remaining: {}", 
                        toReduce, batch.getBatchId(), remainingQuantity);
            }
        }

        if (remainingQuantity > 0) {
            return InventoryUpdateResponse.builder()
                    .success(false)
                    .message("Insufficient inventory. Could not fulfill " + remainingQuantity + " units")
                    .updatedBatchIds(updatedBatchIds)
                    .build();
        }

        return InventoryUpdateResponse.builder()
                .success(true)
                .message("Inventory updated successfully")
                .updatedBatchIds(updatedBatchIds)
                .build();
    }

    @Override
    public boolean checkAvailability(Long productId, Integer quantity) {
        log.info("Checking availability for product {} with quantity {}", productId, quantity);
        
        List<InventoryBatch> batches = repository.findByProductId(productId);
        
        int totalAvailable = batches.stream()
                .mapToInt(InventoryBatch::getQuantity)
                .sum();

        boolean available = totalAvailable >= quantity;
        log.info("Product {}: requested={}, available={}, sufficient={}", 
                productId, quantity, totalAvailable, available);
        
        return available;
    }
}
