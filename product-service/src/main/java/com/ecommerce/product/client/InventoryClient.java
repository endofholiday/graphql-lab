package com.ecommerce.product.client;

import com.ecommerce.product.model.InventoryInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.graphql.client.HttpGraphQlClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class InventoryClient {

    private final HttpGraphQlClient graphQlClient;

    public InventoryClient(
            @Value("${services.inventory.url}") String url) {

        this.graphQlClient = HttpGraphQlClient
                .builder()
                .url(url)
                .build();
    }

    public Mono<InventoryInfo> getInventory(String productId) {

        String query = """
                query GetInventory($productId: ID!) {
                    inventory(productId: $productId) {
                        productId
                        quantity
                        available
                    }
                }
                """;

        return graphQlClient
                .document(query)
                .variable("productId", productId)
                .retrieve("inventory")
                .toEntity(InventoryInfo.class);
    }
}
