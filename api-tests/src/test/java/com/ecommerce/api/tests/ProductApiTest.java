package com.ecommerce.api.tests;

import java.util.Map;

import com.ecommerce.api.client.GraphQLClient;
import com.ecommerce.api.model.GraphQLRequest;
import com.ecommerce.api.util.GraphQLQueryLoader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.hamcrest.Matchers.*;

@DisplayName("Product Service - GraphQL API Tests")
class ProductApiTest {

    private final GraphQLClient client =
            new GraphQLClient("http://localhost:8080");

    @Test
    @DisplayName("TC-01: Verify that all products are returned")
    void shouldReturnAllProducts() {
        String query = GraphQLQueryLoader.load(
                "graphql/product/get-products.graphql"
        );

        var request = new GraphQLRequest(query);

        client.execute(request)
                .then()
                .statusCode(200)
                .body("errors", nullValue())
                .body("data.products", not(empty()))
                .body("data.products.id", everyItem(notNullValue()))
                .body("data.products.name", everyItem(notNullValue()))
                .body("data.products.price", everyItem(greaterThanOrEqualTo(0f)));
    }

    @Test
    @DisplayName("TC-02: Verify product retrieval by ID")
    void shouldReturnProductById() {
        String query = GraphQLQueryLoader.load(
                "graphql/product/get-product.graphql"
        );

        var request = new GraphQLRequest(
                query,
                Map.of("id", "1")
        );

        client.execute(request)
                .then()
                .statusCode(200)
                .body("errors", nullValue())
                .body("data.product", notNullValue())
                .body("data.product.id", equalTo("1"))
                .body("data.product.name", equalTo("Running Shoes"))
                .body("data.product.price", equalTo(120.0f))
                .body("data.product.category", equalTo("Footwear"));
    }

    @ParameterizedTest
    @DisplayName("TC-04: Verify product details for multiple products")
    @CsvSource({
            "1, Running Shoes, 120.0",
            "2, Training T-Shirt, 35.0",
            "3, Sports Backpack, 65.0"
    })
    void shouldReturnProductWithCorrectDetails(
            String id,
            String name,
            float price
    ) {
        String query = GraphQLQueryLoader.load(
                "graphql/product/get-product.graphql"
        );

        var request = new GraphQLRequest(
                query,
                Map.of("id", id)
        );

        client.execute(request)
                .then()
                .statusCode(200)
                .body("errors", nullValue())
                .body("data.product.id", equalTo(id))
                .body("data.product.name", equalTo(name))
                .body("data.product.price", equalTo(price));
    }

    @Test
    @DisplayName("TC-05: Verify that only requested fields are returned")
    void shouldReturnOnlyRequestedFields() {
        String query = GraphQLQueryLoader.load(
                "graphql/product/get-product-basic.graphql"
        );

        var request = new GraphQLRequest(
                query,
                Map.of("id", "1")
        );

        client.execute(request)
                .then()
                .statusCode(200)
                .body("errors", nullValue())
                .body("data.product.id", equalTo("1"))
                .body("data.product.name", equalTo("Running Shoes"))
                .body("data.product.keySet()",
                        containsInAnyOrder("id", "name"));
    }

    @Test
    @DisplayName("TC-06: Verify null response for a non-existing product")
    void shouldReturnNullForNonExistingProduct() {
        String query = GraphQLQueryLoader.load(
                "graphql/product/get-product.graphql"
        );

        var request = new GraphQLRequest(
                query,
                Map.of("id", "non-existing-id")
        );

        client.execute(request)
                .then()
                .statusCode(200)
                .body("errors", nullValue())
                .body("data", notNullValue())
                .body("data", hasKey("product"))
                .body("data.product", nullValue());
    }

    @Test
    @DisplayName("TC-07: Verify validation error for an undefined field")
    void shouldReturnErrorForInvalidField() {
        String query = GraphQLQueryLoader.load(
                "graphql/product/get-product-invalid.graphql"
        );

        var request = new GraphQLRequest(
                query,
                Map.of("id", "1")
        );

        client.execute(request)
                .then()
                .statusCode(200)
                .body("data", nullValue())
                .body("errors", not(empty()))
                .body("errors[0].message",
                        containsString("invalidField"))
                .body("errors[0].extensions.classification",
                        equalTo("ValidationError"));
    }

    @Test
    @DisplayName("TC-08: Verify product creation, retrieval and deletion")
    void shouldAddAndDeleteProduct() {
        String addQuery = GraphQLQueryLoader.load(
                "graphql/product/add-product.graphql"
        );

        String getQuery = GraphQLQueryLoader.load(
                "graphql/product/get-product.graphql"
        );

        String deleteQuery = GraphQLQueryLoader.load(
                "graphql/product/delete-product.graphql"
        );

        var input = Map.of(
                "name", "Test Sneakers",
                "description", "Automation test product",
                "price", 99.99,
                "category", "Footwear"
        );

        var addRequest = new GraphQLRequest(
                addQuery,
                Map.of("input", input)
        );

        String productId = client.execute(addRequest)
                .then()
                .statusCode(200)
                .body("errors", nullValue())
                .body("data.addProduct.id", notNullValue())
                .extract()
                .path("data.addProduct.id");

        var getRequest = new GraphQLRequest(
                getQuery,
                Map.of("id", productId)
        );

        var deleteRequest = new GraphQLRequest(
                deleteQuery,
                Map.of("id", productId)
        );

        try {
            client.execute(getRequest)
                    .then()
                    .statusCode(200)
                    .body("errors", nullValue())
                    .body("data.product.id", equalTo(productId))
                    .body("data.product.name", equalTo("Test Sneakers"))
                    .body("data.product.price", equalTo(99.99f))
                    .body("data.product.category", equalTo("Footwear"));

        } finally {
            client.execute(deleteRequest)
                    .then()
                    .statusCode(200)
                    .body("errors", nullValue())
                    .body("data.deleteProduct", equalTo(true));
        }

        client.execute(getRequest)
                .then()
                .statusCode(200)
                .body("errors", nullValue())
                .body("data.product", nullValue());
    }
}
