package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.InventoryUpdateRequest;
import com.ecommerce.inventory.dto.InventoryUpdateResponse;
import com.ecommerce.inventory.factory.InventoryHandler;
import com.ecommerce.inventory.factory.InventoryHandlerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryHandlerFactory handlerFactory;

    public InventoryResponse getProductInventory(Long productId) {
        log.info("Service: Getting inventory for product {}", productId);
        InventoryHandler handler = handlerFactory.getDefaultHandler();
        return handler.getInventory(productId);
    }

    @Transactional
    public InventoryUpdateResponse updateInventory(InventoryUpdateRequest request) {
        log.info("Service: Updating inventory for product {} with quantity {}", 
                request.getProductId(), request.getQuantity());
        
        InventoryHandler handler = handlerFactory.getDefaultHandler();
        return handler.updateInventory(request);
    }

    public boolean checkProductAvailability(Long productId, Integer quantity) {
        log.info("Service: Checking availability for product {} with quantity {}", 
                productId, quantity);
        
        InventoryHandler handler = handlerFactory.getDefaultHandler();
        return handler.checkAvailability(productId, quantity);
    }
}
