package com.shopzone.config;

import com.shopzone.model.*;
import com.shopzone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CouponRepository couponRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(User.builder()
                    .name("Admin")
                    .email("admin@shopzone.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .emailVerified(true)
                    .build());
            userRepository.save(User.builder()
                    .name("Demo User")
                    .email("user@shopzone.com")
                    .password(passwordEncoder.encode("user123"))
                    .role(Role.USER)
                    .emailVerified(true)
                    .build());
        }

        if (categoryRepository.count() == 0) {
            Category electronics = categoryRepository.save(Category.builder().name("Electronics").build());
            Category fashion = categoryRepository.save(Category.builder().name("Fashion").build());
            Category furniture = categoryRepository.save(Category.builder().name("Furniture").build());
            Category books = categoryRepository.save(Category.builder().name("Books").build());

            Brand apple = brandRepository.save(Brand.builder().name("Apple").build());
            Brand sony = brandRepository.save(Brand.builder().name("Sony").build());
            Brand nike = brandRepository.save(Brand.builder().name("Nike").build());

            productRepository.saveAll(List.of(
                Product.builder().name("iPhone 15").description("Latest Apple smartphone with A17 chip")
                    .price(new BigDecimal("79999")).stock(25)
                    .imageUrl("https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400")
                    .category(electronics).brand(apple).soldCount(120).averageRating(4.5).reviewCount(45).build(),
                Product.builder().name("Sony Headphones").description("Noise cancelling wireless headphones")
                    .price(new BigDecimal("12999")).stock(40)
                    .imageUrl("https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400")
                    .category(electronics).brand(sony).soldCount(85).averageRating(4.3).reviewCount(32).build(),
                Product.builder().name("MacBook Air M3").description("Lightweight laptop for professionals")
                    .price(new BigDecimal("114999")).stock(15)
                    .imageUrl("https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400")
                    .category(electronics).brand(apple).soldCount(60).averageRating(4.8).reviewCount(28).build(),
                Product.builder().name("Nike Air Max").description("Comfortable running shoes")
                    .price(new BigDecimal("8999")).stock(50)
                    .imageUrl("https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400")
                    .category(fashion).brand(nike).soldCount(200).averageRating(4.2).reviewCount(67).build(),
                Product.builder().name("Leather Jacket").description("Premium genuine leather jacket")
                    .price(new BigDecimal("5999")).stock(30)
                    .imageUrl("https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400")
                    .category(fashion).soldCount(45).averageRating(4.0).reviewCount(15).build(),
                Product.builder().name("Study Table").description("Wooden study desk with drawers")
                    .price(new BigDecimal("8999")).stock(20)
                    .imageUrl("https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?w=400")
                    .category(furniture).soldCount(30).averageRating(4.1).reviewCount(12).build(),
                Product.builder().name("Office Chair").description("Ergonomic office chair")
                    .price(new BigDecimal("6999")).stock(35)
                    .imageUrl("https://images.unsplash.com/photo-1580480055273-228ff5388ef8?w=400")
                    .category(furniture).soldCount(55).averageRating(4.4).reviewCount(22).build(),
                Product.builder().name("Clean Code").description("A Handbook of Agile Software Craftsmanship")
                    .price(new BigDecimal("499")).stock(100)
                    .imageUrl("https://images.unsplash.com/photo-1532012197277-da84d127e765?w=400")
                    .category(books).soldCount(300).averageRating(4.9).reviewCount(150).build()
            ));
        }

        if (couponRepository.count() == 0) {
            couponRepository.save(Coupon.builder()
                    .code("WELCOME10")
                    .discountPercent(new BigDecimal("10"))
                    .maxDiscount(new BigDecimal("500"))
                    .minOrderAmount(new BigDecimal("1000"))
                    .expiresAt(LocalDateTime.now().plusYears(1))
                    .active(true)
                    .build());
            couponRepository.save(Coupon.builder()
                    .code("FLAT100")
                    .discountPercent(new BigDecimal("5"))
                    .maxDiscount(new BigDecimal("100"))
                    .minOrderAmount(new BigDecimal("500"))
                    .expiresAt(LocalDateTime.now().plusYears(1))
                    .active(true)
                    .build());
        }
    }
}
