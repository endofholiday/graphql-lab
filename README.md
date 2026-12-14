# GraphQL Microservices & API Test Automation Lab

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-green)
![GraphQL](https://img.shields.io/badge/GraphQL-API-E10098)
![JUnit](https://img.shields.io/badge/JUnit-5-green)
![REST Assured](https://img.shields.io/badge/REST%20Assured-Testing-blue)
![Maven](https://img.shields.io/badge/Maven-Multi--Module-red)

## Overview

A hands-on engineering project demonstrating GraphQL microservice development, service-to-service communication, and automated API testing using Java and Spring Boot.

The project simulates a simplified e-commerce backend consisting of two independent microservices responsible for product catalog management and inventory tracking.

It also includes a dedicated API test automation module covering functional, integration, negative, contract, mutation, and resilience testing scenarios.

## Project Objectives

- Design and implement GraphQL-based microservices.
- Establish GraphQL-to-GraphQL communication between independent services.
- Implement GraphQL queries, mutations, variables, and field resolvers.
- Build a reusable API test automation framework.
- Validate business logic and cross-service data consistency.
- Explore GraphQL schema validation and error handling.
- Verify system behavior during dependent service failures.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Primary programming language |
| Spring Boot 3.5 | Microservice development |
| Spring GraphQL | GraphQL API implementation |
| GraphQL Java | GraphQL query execution and validation |
| Spring WebFlux | Reactive HTTP client support |
| Project Reactor | Reactive service communication |
| REST Assured | API test automation |
| JUnit 5 | Test execution and lifecycle management |
| Hamcrest | Response assertions |
| Jackson | JSON serialization and deserialization |
| Maven | Dependency and multi-module project management |
| Postman | Manual API testing |
| GraphiQL | Interactive GraphQL exploration |

## System Architecture

```text
                    API Tests / Client
                            |
                       GraphQL API
                            |
                            v
                +-----------------------+
                |    Product Service    |
                |    localhost:8080     |
                +-----------------------+
                            |
                    Inventory Resolver
                            |
                    HTTP GraphQL Client
                            |
                            v
                +-----------------------+
                |   Inventory Service   |
                |    localhost:8081     |
                +-----------------------+
```

Both microservices expose independent GraphQL APIs.

The Product Service retrieves inventory information dynamically through a dedicated field resolver. Communication between the services is performed using GraphQL over HTTP rather than traditional REST endpoints.

## Microservices

### Product Service

Port: `8080`

Responsible for product catalog management.

Supported operations:

- Retrieve all products.
- Retrieve a product by ID.
- Create a new product.
- Delete an existing product.
- Retrieve product information enriched with inventory data.

GraphQL operations:

| Operation | Type |
|---|---|
| `products` | Query |
| `product` | Query |
| `addProduct` | Mutation |
| `deleteProduct` | Mutation |
| `Product.inventory` | Field Resolver |

### Inventory Service

Port: `8081`

Responsible for inventory management and product availability.

Supported operations:

- Retrieve inventory information by product ID.
- Update product quantity.
- Determine product availability based on inventory quantity.

GraphQL operations:

| Operation | Type |
|---|---|
| `inventory` | Query |
| `updateInventory` | Mutation |

## GraphQL Service-to-Service Communication

The Product Service uses Spring's `HttpGraphQlClient` to communicate with the Inventory Service.

When a client requests inventory information as part of a product query, the GraphQL engine invokes a dedicated resolver implemented using `@SchemaMapping`.

The resolver retrieves inventory information from the Inventory Service and returns it as part of the original GraphQL response.

The implementation demonstrates:

- Field-level resolution.
- Reactive HTTP communication using `Mono`.
- Dynamic data retrieval.
- Separation of microservice responsibilities.
- Conditional execution based on the GraphQL selection set.
- Composition of data from multiple services.

If the inventory field is not requested, its resolver does not need to retrieve inventory information.

## Example GraphQL Query

```graphql
query GetProductWithInventory($id: ID!) {
    product(id: $id) {
        id
        name
        price
        inventory {
            productId
            quantity
            available
        }
    }
}
```

Variables:

```json
{
    "id": "1"
}
```

Example response:

```json
{
    "data": {
        "product": {
            "id": "1",
            "name": "Running Shoes",
            "price": 120.0,
            "inventory": {
                "productId": "1",
                "quantity": 25,
                "available": true
            }
        }
    }
}
```

## Project Structure

```text
graphql-lab/
|
|-- product-service/
|   |-- src/main/java/
|   |   |-- client/
|   |   |-- controller/
|   |   |-- model/
|   |   `-- service/
|   |-- src/main/resources/
|   |   `-- graphql/
|   `-- pom.xml
|
|-- inventory-service/
|   |-- src/main/java/
|   |   |-- controller/
|   |   |-- model/
|   |   `-- service/
|   |-- src/main/resources/
|   |   `-- graphql/
|   `-- pom.xml
|
|-- api-tests/
|   |-- src/test/java/
|   |   |-- client/
|   |   |-- model/
|   |   |-- tests/
|   |   `-- util/
|   |-- src/test/resources/
|   |   `-- graphql/
|   |       |-- product/
|   |       `-- inventory/
|   `-- pom.xml
|
|-- .graphqlrc.yml
|-- pom.xml
`-- README.md
```

## API Test Automation Framework

The project includes a dedicated Maven module for black-box GraphQL API testing using REST Assured and JUnit 5.

The framework separates HTTP communication, request models, GraphQL operations, utility classes, and test scenarios.

### Framework Components

| Component | Responsibility |
|---|---|
| `GraphQLClient` | Executes GraphQL HTTP requests |
| `GraphQLRequest` | Represents GraphQL queries and variables |
| `GraphQLQueryLoader` | Loads GraphQL operations from resource files |
| `ProductApiTest` | Validates Product Service functionality |
| `IntegrationApiTest` | Validates cross-service communication and resilience |

GraphQL queries and mutations are stored in external `.graphql` resource files rather than being embedded directly in Java test methods.

This improves maintainability, readability, and reusability.

### Test Automation Features

- Reusable GraphQL HTTP client.
- Java records for request models.
- JSON serialization using Jackson.
- External GraphQL query and mutation files.
- Parameterized testing with JUnit 5.
- Human-readable test names using `@DisplayName`.
- Test categorization using `@Tag`.
- Request chaining and response data extraction.
- Dynamic test data management.
- Test data cleanup and state restoration.
- GraphQL response and error validation.
- Cross-service integration testing.

## Test Coverage

The test suite contains 10 test scenarios, resulting in 12 test invocations when all parameterized cases and the resilience scenario are executed.

| ID | Test Scenario | Testing Type |
|---|---|---|
| TC-01 | Retrieve all products | Functional |
| TC-02 | Retrieve product by ID | Functional |
| TC-03 | Retrieve product with inventory details | Integration |
| TC-04 | Validate multiple products using parameterized tests | Data-driven |
| TC-05 | Verify that only requested fields are returned | Contract |
| TC-06 | Retrieve a non-existing product | Negative |
| TC-07 | Request an undefined GraphQL field | Schema validation |
| TC-08 | Create, retrieve, and delete a product | Mutation / CRUD |
| TC-09 | Verify inventory updates across microservices | Integration |
| TC-10 | Verify behavior when Inventory Service is unavailable | Resilience |

## GraphQL Testing Concepts

The automated test suite covers the following GraphQL-specific concepts:

- Queries and mutations.
- GraphQL variables and input objects.
- Selection sets.
- Nullable and non-nullable fields.
- Schema validation.
- Nested object validation.
- GraphQL errors.
- Partial responses.
- Error propagation.
- Field resolvers.
- Cross-service data consistency.

Unlike traditional REST API testing, GraphQL testing requires validation of both HTTP status codes and the GraphQL response structure, including the `data` and `errors` fields.

## Resilience Testing

The resilience test verifies Product Service behavior when the dependent Inventory Service becomes unavailable.

Since the inventory field is nullable, a failure in its resolver can produce a partial GraphQL response while preserving unaffected product information.

Example:

```json
{
    "data": {
        "product": {
            "id": "1",
            "name": "Running Shoes",
            "price": 120.0,
            "inventory": null
        }
    },
    "errors": [
        {
            "message": "INTERNAL_ERROR",
            "path": [
                "product",
                "inventory"
            ]
        }
    ]
}
```

The exact error message depends on the server's exception handling configuration.

## Getting Started

### Prerequisites

- Java 21 or later.
- Maven.
- IntelliJ IDEA or another Java IDE.

### Build the Project

From the root directory:

```bash
mvn clean install -DskipTests
```

### Start Product Service

```bash
mvn -pl product-service spring-boot:run
```

### Start Inventory Service

In a separate terminal:

```bash
mvn -pl inventory-service spring-boot:run
```

### Available Endpoints

| Service | GraphQL API | GraphiQL |
|---|---|---|
| Product Service | `localhost:8080/graphql` | `localhost:8080/graphiql` |
| Inventory Service | `localhost:8081/graphql` | `localhost:8081/graphiql` |

## Running Automated Tests

Both microservices must be running before executing the regular API test suite.

### Run Regular API Tests

```bash
mvn -pl api-tests test -DexcludedGroups=resilience
```

### Run Resilience Tests

Stop Inventory Service while keeping Product Service running.

Execute:

```bash
mvn -pl api-tests test -Dgroups=resilience
```

Restart Inventory Service after completing the resilience test.

### Test Reports

Maven Surefire test reports are available in:

```text
api-tests/target/surefire-reports/
```

Tests can also be executed directly from IntelliJ IDEA using the JUnit test runner.

## Current Limitations

This project is an educational engineering lab rather than a production-ready e-commerce platform.

- Data is stored in memory.
- Services must be started separately.
- Resilience testing currently requires manual failure simulation.
- Some tests use shared inventory fixtures and are intended for sequential execution.
- Authentication and authorization are not implemented.
- Persistent database integration is not implemented.

## Future Improvements

- Docker and Docker Compose integration.
- Testcontainers integration.
- WireMock-based dependency simulation.
- Toxiproxy-based network failure simulation.
- Spring GraphQL slice testing with `@GraphQlTest`.
- PostgreSQL integration.
- Authentication and authorization.
- Allure test reporting.
- GitHub Actions CI pipeline.
- Automated environment provisioning.
- Parallel test execution and isolated test data.
- GraphQL performance and load testing.
- Distributed tracing and observability.

## Author

**Artyom Blinov**

Software Engineer | Java | QA Automation | Microservices

This project was developed as a practical exploration of GraphQL microservice architecture and modern API test automation.