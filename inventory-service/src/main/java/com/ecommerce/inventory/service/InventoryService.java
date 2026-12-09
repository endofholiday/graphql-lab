package com.ecommerce.inventory.service;

import com.ecommerce.inventory.model.Inventory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InventoryService {

    private final Map<String, Inventory> inventory = new ConcurrentHashMap<>();

    public InventoryService() {
        inventory.put("1", new Inventory("1", 25, true));
        inventory.put("2", new Inventory("2", 10, true));
        inventory.put("3", new Inventory("3", 0, false));
    }

    public Inventory getInventory(String productId) {
        return inventory.get(productId);
    }

    public Inventory updateInventory(String productId, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative");
        }

        Inventory item = new Inventory(
                productId,
                quantity,
                quantity > 0
        );

        inventory.put(productId, item);

        return item;
    }
}
