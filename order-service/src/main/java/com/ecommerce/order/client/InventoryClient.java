package com.ecommerce.order.client;

import com.ecommerce.order.dto.InventoryResponse;
import com.ecommerce.order.dto.InventoryUpdateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${inventory.service.url}")
    private String inventoryServiceUrl;

    public InventoryResponse getInventory(Long productId) {
        log.info("Fetching inventory for product {} from Inventory Service", productId);
        
        try {
            return webClientBuilder.build()
                    .get()
                    .uri(inventoryServiceUrl + "/inventory/{productId}", productId)
                    .retrieve()
                    .bodyToMono(InventoryResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Error fetching inventory for product {}: {}", productId, e.getMessage());
            throw new RuntimeException("Failed to fetch inventory: " + e.getMessage(), e);
        }
    }

    public boolean checkAvailability(Long productId, Integer quantity) {
        log.info("Checking availability for product {} with quantity {}", productId, quantity);
        
        try {
            Boolean result = webClientBuilder.build()
                    .get()
                    .uri(inventoryServiceUrl + "/inventory/check/{productId}/{quantity}", 
                         productId, quantity)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();
            
            return result != null && result;
        } catch (Exception e) {
            log.error("Error checking availability for product {}: {}", productId, e.getMessage());
            return false;
        }
    }

    public boolean updateInventory(InventoryUpdateRequest request) {
        log.info("Updating inventory for product {} with quantity {}", 
                request.getProductId(), request.getQuantity());
        
        try {
            webClientBuilder.build()
                    .post()
                    .uri(inventoryServiceUrl + "/inventory/update")
                    .body(Mono.just(request), InventoryUpdateRequest.class)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
            
            return true;
        } catch (Exception e) {
            log.error("Error updating inventory: {}", e.getMessage());
            return false;
        }
    }
}
