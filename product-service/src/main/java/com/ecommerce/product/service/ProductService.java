package com.ecommerce.product.service;

import com.ecommerce.product.model.Product;
import com.ecommerce.product.model.ProductInput;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ProductService {

    private final Map<String, Product> products = new ConcurrentHashMap<>();

    public ProductService() {
        products.put("1", new Product(
                "1", "Running Shoes",
                "Lightweight running shoes",
                120.0, "Footwear")
        );

        products.put("2", new Product(
                "2", "Training T-Shirt",
                "Breathable sports shirt",
                35.0, "Clothing")
        );

        products.put("3", new Product(
                "3", "Sports Backpack",
                "Water-resistant backpack",
                65.0, "Accessories")
        );
    }

    public List<Product> getProducts() {
        return List.copyOf(products.values());
    }

    public Product getProduct(String id) {
        return products.get(id);
    }

    public Product addProduct(ProductInput input) {
        String id = UUID.randomUUID().toString();

        Product product = new Product(
                id,
                input.name(),
                input.description(),
                input.price(),
                input.category()
        );

        products.put(id, product);

        return product;
    }

    public boolean deleteProduct(String id) {
        return products.remove(id) != null;
    }
}
