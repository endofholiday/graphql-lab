package com.ecommerce.api.tests;

import com.ecommerce.api.client.GraphQLClient;
import com.ecommerce.api.model.GraphQLRequest;
import com.ecommerce.api.util.GraphQLQueryLoader;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

class ProductApiTest {

    private final GraphQLClient client =
            new GraphQLClient("http://localhost:8080");

    @Test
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
}