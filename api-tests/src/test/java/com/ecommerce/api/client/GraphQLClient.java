package com.ecommerce.api.client;

import com.ecommerce.api.model.GraphQLRequest;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public class GraphQLClient {

    private final String baseUrl;

    public GraphQLClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Response execute(GraphQLRequest request) {
        return given()
                .baseUri(baseUrl)
                .contentType(JSON)
                .body(request)
                .when()
                .post("/graphql");
    }
}
