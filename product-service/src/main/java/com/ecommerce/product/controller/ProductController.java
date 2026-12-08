package com.ecommerce.product.controller;

import com.ecommerce.product.model.Product;
import com.ecommerce.product.model.ProductInput;
import com.ecommerce.product.service.ProductService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @QueryMapping
    public List<Product> products() {
        return productService.getProducts();
    }

    @QueryMapping
    public Product product(@Argument String id) {
        return productService.getProduct(id);
    }

    @MutationMapping
    public Product addProduct(@Argument ProductInput input) {
        return productService.addProduct(input);
    }

    @MutationMapping
    public boolean deleteProduct(@Argument String id) {
        return productService.deleteProduct(id);
    }
}