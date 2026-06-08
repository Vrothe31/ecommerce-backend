package com.shopzone.service;

import com.shopzone.dto.PageResponse;
import com.shopzone.dto.ProductDto;
import com.shopzone.dto.ProductRequest;
import com.shopzone.model.Brand;
import com.shopzone.model.Category;
import com.shopzone.model.Product;
import com.shopzone.repository.BrandRepository;
import com.shopzone.repository.CategoryRepository;
import com.shopzone.repository.ProductRepository;
import com.shopzone.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final WebSocketService webSocketService;

    public PageResponse<ProductDto> search(String search, Long categoryId, Long brandId,
            BigDecimal minPrice, BigDecimal maxPrice, Double minRating,
            String sortBy, String sortDir, int page, int size) {
        Specification<Product> spec = Specification.where(ProductSpecification.hasSearch(search))
                .and(ProductSpecification.hasCategory(categoryId))
                .and(ProductSpecification.hasBrand(brandId))
                .and(ProductSpecification.minPrice(minPrice))
                .and(ProductSpecification.maxPrice(maxPrice))
                .and(ProductSpecification.minRating(minRating));

        Sort sort = buildSort(sortBy, sortDir);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> result = productRepository.findAll(spec, pageable);

        return PageResponse.<ProductDto>builder()
                .content(result.getContent().stream().map(this::toDto).toList())
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    public List<ProductDto> getAll(String search, Long categoryId) {
        PageResponse<ProductDto> page = search(search, categoryId, null, null, null, null, null, "asc", 0, 1000);
        return page.getContent();
    }

    public ProductDto getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return toDto(product);
    }

    @Transactional
    public ProductDto create(ProductRequest request) {
        Product product = buildProduct(new Product(), request);
        return toDto(productRepository.save(product));
    }

    @Transactional
    public ProductDto update(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return toDto(productRepository.save(buildProduct(product, request)));
    }

    @Transactional
    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    @Transactional
    public void updateStock(Long productId, int newStock) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setStock(newStock);
        productRepository.save(product);
        webSocketService.broadcastStockUpdate(new com.shopzone.dto.StockUpdateMessage(
                product.getId(), product.getStock(), product.getName()));
    }

    public List<ProductDto> getTopSelling() {
        return productRepository.findTop5ByOrderBySoldCountDesc()
                .stream().map(this::toDto).toList();
    }

    private Product buildProduct(Product product, ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        Brand brand = null;
        if (request.getBrandId() != null) {
            brand = brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new RuntimeException("Brand not found"));
        }
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        if (request.getImages() != null) {
            product.setImages(new ArrayList<>(request.getImages()));
        }
        product.setCategory(category);
        product.setBrand(brand);
        return product;
    }

    private Sort buildSort(String sortBy, String sortDir) {
        if (sortBy == null || sortBy.isBlank()) return Sort.by("id").ascending();
        Sort.Direction dir = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return switch (sortBy.toLowerCase()) {
            case "price" -> Sort.by(dir, "price");
            case "rating" -> Sort.by(dir, "averageRating");
            case "popularity" -> Sort.by(dir, "soldCount");
            default -> Sort.by(dir, "name");
        };
    }

    public ProductDto toDto(Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .imageUrl(product.getImageUrl())
                .images(product.getImages())
                .category(product.getCategory() != null ? product.getCategory().getName() : null)
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .brand(product.getBrand() != null ? product.getBrand().getName() : null)
                .brandId(product.getBrand() != null ? product.getBrand().getId() : null)
                .averageRating(product.getAverageRating())
                .reviewCount(product.getReviewCount())
                .soldCount(product.getSoldCount())
                .build();
    }
}
