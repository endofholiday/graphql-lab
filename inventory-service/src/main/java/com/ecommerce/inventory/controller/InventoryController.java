package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.model.Inventory;
import com.ecommerce.inventory.service.InventoryService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @QueryMapping
    public Inventory inventory(@Argument String productId) {
        return inventoryService.getInventory(productId);
    }

    @MutationMapping
    public Inventory updateInventory(
            @Argument String productId,
            @Argument int quantity) {

        return inventoryService.updateInventory(productId, quantity);
    }
}
