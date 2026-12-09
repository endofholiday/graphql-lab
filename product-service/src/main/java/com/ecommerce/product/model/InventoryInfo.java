package com.ecommerce.product.model;

public record InventoryInfo(
        String productId,
        int quantity,
        boolean available
) {
}
