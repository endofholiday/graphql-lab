package com.ecommerce.inventory.model;

public record Inventory(
        String productId,
        int quantity,
        boolean available
) {
}

