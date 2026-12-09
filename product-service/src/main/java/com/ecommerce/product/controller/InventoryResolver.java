package com.ecommerce.product.controller;

import com.ecommerce.product.client.InventoryClient;
import com.ecommerce.product.model.InventoryInfo;
import com.ecommerce.product.model.Product;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

@Controller
public class InventoryResolver {

    private final InventoryClient inventoryClient;

    public InventoryResolver(InventoryClient inventoryClient) {
        this.inventoryClient = inventoryClient;
    }

    @SchemaMapping(typeName = "Product", field = "inventory")
    public Mono<InventoryInfo> inventory(Product product) {
        return inventoryClient.getInventory(product.id());
    }
}
