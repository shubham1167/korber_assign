package com.ecommerce.inventory.factory;

import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.InventoryUpdateRequest;
import com.ecommerce.inventory.dto.InventoryUpdateResponse;

public interface InventoryHandler {
    
    InventoryResponse getInventory(Long productId);
    
    InventoryUpdateResponse updateInventory(InventoryUpdateRequest request);
    
    boolean checkAvailability(Long productId, Integer quantity);
}
