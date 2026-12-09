package com.ecommerce_backend.config;

import com.ecommerce_backend.entity.Category;
import com.ecommerce_backend.entity.Product;
import com.ecommerce_backend.repository.CategoryRepository;
import com.ecommerce_backend.repository.ProductRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DatabaseSeeder implements ApplicationRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DatabaseSeeder(CategoryRepository categoryRepository,
                          ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedCategory("Electronics", "electronics");
        seedCategory("Fashion", "fashion");
        seedCategory("Home & Kitchen", "home-kitchen");
        seedCategory("Sports", "sports");
        seedCategory("Books", "books");

        seedProduct("Wireless Headphones", "wireless-headphones", "Electronics", "wireless-bluetooth-headphones", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800", "4999", 25);
        seedProduct("Smartphone", "smartphone", "Electronics", "latest-android-smartphone", "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800", "24999", 18);
        seedProduct("Laptop", "laptop", "Electronics", "lightweight-business-laptop", "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=800", "55999", 12);
        seedProduct("Smart Watch", "smart-watch", "Electronics", "fitness-smart-watch", "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800", "6999", 30);
        seedProduct("Bluetooth Speaker", "bluetooth-speaker", "Electronics", "portable-bluetooth-speaker", "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=800", "2499", 40);

        seedProduct("Men's Sneakers", "mens-sneakers", "Fashion", "comfortable-casual-sneakers", "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800", "2999", 35);
        seedProduct("Women's Kurti", "womens-kurti", "Fashion", "printed-cotton-kurti", "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=800", "1499", 45);
        seedProduct("Classic Jeans", "classic-jeans", "Fashion", "classic-blue-denim-jeans", "https://images.unsplash.com/photo-1542272604-787c3835535d?w=800", "2299", 38);
        seedProduct("Leather Wallet", "leather-wallet", "Fashion", "genuine-leather-wallet", "https://images.unsplash.com/photo-1627123424574-724758594e93?w=800", "899", 50);
        seedProduct("Analog Watch", "analog-watch", "Fashion", "minimal-analog-wrist-watch", "https://images.unsplash.com/photo-1524805444758-089113d48a6d?w=800", "1999", 22);

        seedProduct("Coffee Maker", "coffee-maker", "Home & Kitchen", "automatic-coffee-maker", "https://images.unsplash.com/photo-1517668808822-9ebb02f2a0e6?w=800", "3999", 20);
        seedProduct("Air Fryer", "air-fryer", "Home & Kitchen", "digital-air-fryer", "https://images.unsplash.com/photo-1585515320310-259814833e62?w=800", "6499", 16);
        seedProduct("Cookware Set", "cookware-set", "Home & Kitchen", "non-stick-cookware-set", "https://images.unsplash.com/photo-1584990347449-5f8a5bc0fbeb?w=800", "3499", 28);
        seedProduct("Table Lamp", "table-lamp", "Home & Kitchen", "modern-led-table-lamp", "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=800", "1299", 32);
        seedProduct("Water Bottle", "water-bottle", "Sports", "insulated-stainless-steel-bottle", "https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=800", "799", 60);

        seedProduct("Yoga Mat", "yoga-mat", "Sports", "anti-slip-yoga-mat", "https://images.unsplash.com/photo-1599447292180-45fd84092ef4?w=800", "999", 55);
        seedProduct("Dumbbell Set", "dumbbell-set", "Sports", "adjustable-dumbbell-set", "https://images.unsplash.com/photo-1586401100295-7a8096fd231a?w=800", "4499", 14);
        seedProduct("Badminton Racket", "badminton-racket", "Sports", "lightweight-badminton-racket", "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?w=800", "1799", 36);
        seedProduct("Atomic Habits", "atomic-habits", "Books", "bestselling-self-development-book", "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=800", "499", 70);
        seedProduct("The Alchemist", "the-alchemist", "Books", "classic-inspirational-novel", "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=800", "399", 65);
    }

    private void seedCategory(String name, String slug) {
        if (categoryRepository.findBySlugIgnoreCase(slug).isEmpty()) {
            categoryRepository.save(new Category(name, slug));
        }
    }

    private void seedProduct(String name, String slug, String categoryName,
                             String description, String imageUrl, String price, int stock) {
        var existingProduct = productRepository.findBySlugIgnoreCase(slug);
        if (existingProduct.isPresent()) {
            Product product = existingProduct.get();
            if (product.getImageUrl() == null || product.getImageUrl().isBlank()) {
                product.update(product.getName(), product.getSlug(), product.getDescription(),
                        imageUrl, product.getPrice(), product.getStockQuantity(),
                        product.isActive(), product.getCategory());
                productRepository.save(product);
            }
            return;
        }

        Category category = categoryRepository.findByNameIgnoreCase(categoryName)
                .orElseThrow(() -> new IllegalStateException("Missing category: " + categoryName));

        Product product = new Product(
                name,
                slug,
                description,
                imageUrl,
                new BigDecimal(price),
                stock,
                category
        );
        productRepository.save(product);
    }
}
