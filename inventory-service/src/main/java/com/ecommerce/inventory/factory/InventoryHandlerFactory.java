package com.ecommerce.inventory.factory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class InventoryHandlerFactory {

    private final InventoryHandler fifoHandler;

    @Autowired
    public InventoryHandlerFactory(@Qualifier("fifoHandler") InventoryHandler fifoHandler) {
        this.fifoHandler = fifoHandler;
    }

    public InventoryHandler getHandler(String strategyType) {
        return fifoHandler;
    }

    public InventoryHandler getDefaultHandler() {
        return fifoHandler;
    }
}
