package com.shopzone.dto;

import com.shopzone.model.OrderStatus;
import com.shopzone.model.PaymentMethod;
import com.shopzone.model.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderDto {
    private Long id;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private String couponCode;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private String shippingName;
    private String shippingPhone;
    private String shippingAddress;
    private String shippingCity;
    private String shippingState;
    private String shippingPincode;
    private LocalDateTime createdAt;
    private List<OrderItemDto> items;
    private String userName;
    private String userEmail;
}
