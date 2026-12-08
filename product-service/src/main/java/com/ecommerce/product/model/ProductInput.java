package com.ecommerce.product.model;

public record ProductInput(
        String name,
        String description,
        double price,
        String category
) {
}