package com.shopzone.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String imageUrl;
    private List<String> images;
    private String category;
    private Long categoryId;
    private String brand;
    private Long brandId;
    private Double averageRating;
    private Integer reviewCount;
    private Integer soldCount;
}
