package com.ecommerce.api.tests;

import com.ecommerce.api.client.GraphQLClient;
import com.ecommerce.api.model.GraphQLRequest;
import com.ecommerce.api.util.GraphQLQueryLoader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;

@DisplayName("Product & Inventory - Integration Tests")
class IntegrationApiTest {

    private final GraphQLClient productClient =
            new GraphQLClient("http://localhost:8080");

    private final GraphQLClient inventoryClient =
            new GraphQLClient("http://localhost:8081");

    @Test
    @DisplayName("TC-03: Verify product retrieval with inventory details")
    void shouldReturnProductWithInventory() {
        String query = GraphQLQueryLoader.load(
                "graphql/product/get-product-with-inventory.graphql"
        );

        var request = new GraphQLRequest(
                query,
                Map.of("id", "1")
        );

        productClient.execute(request)
                .then()
                .statusCode(200)
                .body("errors", nullValue())
                .body("data.product.id", equalTo("1"))
                .body("data.product.name", equalTo("Running Shoes"))
                .body("data.product.price", equalTo(120.0f))
                .body("data.product.inventory", notNullValue())
                .body("data.product.inventory.productId", equalTo("1"))
                .body("data.product.inventory.quantity", equalTo(25))
                .body("data.product.inventory.available", equalTo(true));
    }

    @Test
    @DisplayName("TC-09: Verify inventory updates across microservices")
    void shouldReflectUpdatedInventoryInProduct() {
        String inventoryQuery = GraphQLQueryLoader.load(
                "graphql/inventory/get-inventory.graphql"
        );

        String updateQuery = GraphQLQueryLoader.load(
                "graphql/inventory/update-inventory.graphql"
        );

        String productQuery = GraphQLQueryLoader.load(
                "graphql/product/get-product-with-inventory.graphql"
        );

        String productId = "1";

        var inventoryRequest = new GraphQLRequest(
                inventoryQuery,
                Map.of("productId", productId)
        );

        int originalQuantity = inventoryClient.execute(inventoryRequest)
                .then()
                .statusCode(200)
                .body("errors", nullValue())
                .extract()
                .path("data.inventory.quantity");

        var updateRequest = new GraphQLRequest(
                updateQuery,
                Map.of(
                        "productId", productId,
                        "quantity", 0
                )
        );

        var productRequest = new GraphQLRequest(
                productQuery,
                Map.of("id", productId)
        );

        try {
            inventoryClient.execute(updateRequest)
                    .then()
                    .statusCode(200)
                    .body("errors", nullValue())
                    .body("data.updateInventory.quantity", equalTo(0))
                    .body("data.updateInventory.available", equalTo(false));

            productClient.execute(productRequest)
                    .then()
                    .statusCode(200)
                    .body("errors", nullValue())
                    .body("data.product.id", equalTo(productId))
                    .body("data.product.inventory.productId", equalTo(productId))
                    .body("data.product.inventory.quantity", equalTo(0))
                    .body("data.product.inventory.available", equalTo(false));

        } finally {
            var restoreRequest = new GraphQLRequest(
                    updateQuery,
                    Map.of(
                            "productId", productId,
                            "quantity", originalQuantity
                    )
            );

            inventoryClient.execute(restoreRequest)
                    .then()
                    .statusCode(200)
                    .body("errors", nullValue())
                    .body("data.updateInventory.quantity",
                            equalTo(originalQuantity));
        }
    }

    @Test
    @Tag("resilience")
    @DisplayName("TC-10: Verify partial response when Inventory Service is unavailable")
    void shouldReturnPartialResponseWhenInventoryUnavailable() {
        String query = GraphQLQueryLoader.load(
                "graphql/product/get-product-with-inventory.graphql"
        );

        var request = new GraphQLRequest(
                query,
                Map.of("id", "1")
        );

        productClient.execute(request)
                .then()
                .statusCode(200)
                .body("data.product.id", equalTo("1"))
                .body("data.product.name", equalTo("Running Shoes"))
                .body("data.product.price", equalTo(120.0f))
                .body("data.product.inventory", nullValue())
                .body("errors", not(empty()))
                .body("errors[0].path",
                        contains("product", "inventory"));
    }
}
