package com.shopzone.config;

import com.shopzone.model.*;
import com.shopzone.repository.CategoryRepository;
import com.shopzone.repository.ProductRepository;
import com.shopzone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(User.builder()
                    .name("Admin")
                    .email("admin@shopzone.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build());
            userRepository.save(User.builder()
                    .name("Demo User")
                    .email("user@shopzone.com")
                    .password(passwordEncoder.encode("user123"))
                    .role(Role.USER)
                    .build());
        }

        if (categoryRepository.count() == 0) {
            Category electronics = categoryRepository.save(Category.builder().name("Electronics").build());
            Category fashion = categoryRepository.save(Category.builder().name("Fashion").build());
            Category furniture = categoryRepository.save(Category.builder().name("Furniture").build());
            Category books = categoryRepository.save(Category.builder().name("Books").build());

            productRepository.saveAll(List.of(
                Product.builder().name("iPhone 15").description("Latest Apple smartphone with A17 chip")
                    .price(new BigDecimal("79999")).stock(25)
                    .imageUrl("https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400")
                    .category(electronics).build(),
                Product.builder().name("Sony Headphones").description("Noise cancelling wireless headphones")
                    .price(new BigDecimal("12999")).stock(40)
                    .imageUrl("https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400")
                    .category(electronics).build(),
                Product.builder().name("MacBook Air M3").description("Lightweight laptop for professionals")
                    .price(new BigDecimal("114999")).stock(15)
                    .imageUrl("https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400")
                    .category(electronics).build(),
                Product.builder().name("Nike Air Max").description("Comfortable running shoes")
                    .price(new BigDecimal("8999")).stock(50)
                    .imageUrl("https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400")
                    .category(fashion).build(),
                Product.builder().name("Leather Jacket").description("Premium genuine leather jacket")
                    .price(new BigDecimal("5999")).stock(30)
                    .imageUrl("https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400")
                    .category(fashion).build(),
                Product.builder().name("Study Table").description("Wooden study desk with drawers")
                    .price(new BigDecimal("8999")).stock(20)
                    .imageUrl("https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?w=400")
                    .category(furniture).build(),
                Product.builder().name("Office Chair").description("Ergonomic office chair")
                    .price(new BigDecimal("6999")).stock(35)
                    .imageUrl("https://images.unsplash.com/photo-1580480055273-228ff5388ef8?w=400")
                    .category(furniture).build(),
                Product.builder().name("Clean Code").description("A Handbook of Agile Software Craftsmanship")
                    .price(new BigDecimal("499")).stock(100)
                    .imageUrl("https://images.unsplash.com/photo-1532012197277-da84d127e765?w=400")
                    .category(books).build()
            ));
        }
    }
}
