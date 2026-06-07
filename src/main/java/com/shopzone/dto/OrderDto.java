package com.shopzone.dto;

import com.shopzone.model.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderDto {
    private Long id;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private DeliveryAddressDto deliveryAddress;
    private LocalDate estimatedDeliveryDate;
    private String deliveryAgentName;
    private String deliveryAgentPhone;
    private List<OrderItemDto> items;
}
