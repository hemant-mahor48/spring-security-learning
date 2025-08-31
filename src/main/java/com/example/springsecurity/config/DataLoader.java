package com.example.springsecurity.config;

import com.example.springsecurity.entities.Product;
import com.example.springsecurity.entities.User;
import com.example.springsecurity.repositories.ProductRepository;
import com.example.springsecurity.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() == 0) {
            loadSampleProducts();
        }
    }


    private void loadSampleProducts() {
        // Create sample products
        productRepository.save(new Product("Laptop Pro", "High-performance laptop for professionals", 
            new BigDecimal("1299.99"), 10, "Electronics"));
        productRepository.save(new Product("Wireless Mouse", "Ergonomic wireless mouse with long battery life", 
            new BigDecimal("29.99"), 50, "Electronics"));
        productRepository.save(new Product("Office Chair", "Comfortable ergonomic office chair", 
            new BigDecimal("299.99"), 15, "Furniture"));
        productRepository.save(new Product("Desk Lamp", "Adjustable LED desk lamp with USB charging port", 
            new BigDecimal("89.99"), 25, "Furniture"));
        productRepository.save(new Product("Coffee Maker", "Automatic drip coffee maker with timer", 
            new BigDecimal("149.99"), 8, "Appliances"));
        productRepository.save(new Product("Smartphone Case", "Protective case for latest smartphone models", 
            new BigDecimal("19.99"), 100, "Accessories"));
        productRepository.save(new Product("Monitor Stand", "Adjustable monitor stand with storage drawer", 
            new BigDecimal("79.99"), 20, "Electronics"));
        productRepository.save(new Product("Keyboard", "Mechanical keyboard with backlit keys", 
            new BigDecimal("149.99"), 30, "Electronics"));
        productRepository.save(new Product("Water Bottle", "Insulated stainless steel water bottle", 
            new BigDecimal("24.99"), 75, "Accessories"));
        productRepository.save(new Product("Notebook Set", "Set of 3 premium notebooks for note-taking", 
            new BigDecimal("34.99"), 40, "Stationery"));

        System.out.println("✅ Loaded " + productRepository.count() + " sample products");
    }
}