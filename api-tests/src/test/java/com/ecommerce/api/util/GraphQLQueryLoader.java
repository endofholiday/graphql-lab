package com.ecommerce.api.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public final class GraphQLQueryLoader {

    private GraphQLQueryLoader() {
    }

    public static String load(String path) {
        try (InputStream stream = GraphQLQueryLoader.class
                .getClassLoader()
                .getResourceAsStream(path)) {

            if (stream == null) {
                throw new IllegalArgumentException(
                        "GraphQL query not found: " + path
                );
            }

            return new String(
                    stream.readAllBytes(),
                    StandardCharsets.UTF_8
            );

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Failed to read GraphQL query: " + path, e
            );
        }
    }
}
