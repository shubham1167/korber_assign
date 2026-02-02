package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.InventoryUpdateRequest;
import com.ecommerce.inventory.dto.InventoryUpdateResponse;
import com.ecommerce.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory Management", description = "APIs for managing product inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/{productId}")
    @Operation(summary = "Get inventory batches", 
               description = "Returns list of inventory batches sorted by expiry date for a given product")
    public ResponseEntity<InventoryResponse> getInventory(@PathVariable Long productId) {
        log.info("Controller: Received request to get inventory for product {}", productId);
        
        InventoryResponse response = inventoryService.getProductInventory(productId);
        
        if (response.getBatches().isEmpty()) {
            log.warn("No inventory found for product {}", productId);
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update")
    @Operation(summary = "Update inventory", 
               description = "Updates inventory after an order is placed")
    public ResponseEntity<InventoryUpdateResponse> updateInventory(
            @RequestBody InventoryUpdateRequest request) {
        
        log.info("Controller: Received request to update inventory for product {} with quantity {}", 
                request.getProductId(), request.getQuantity());
        
        InventoryUpdateResponse response = inventoryService.updateInventory(request);
        
        if (!response.isSuccess()) {
            return ResponseEntity.badRequest().body(response);
        }
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check/{productId}/{quantity}")
    @Operation(summary = "Check availability", 
               description = "Checks if requested quantity is available for a product")
    public ResponseEntity<Boolean> checkAvailability(
            @PathVariable Long productId, 
            @PathVariable Integer quantity) {
        
        log.info("Controller: Checking availability for product {} with quantity {}", 
                productId, quantity);
        
        boolean available = inventoryService.checkProductAvailability(productId, quantity);
        return ResponseEntity.ok(available);
    }
}
