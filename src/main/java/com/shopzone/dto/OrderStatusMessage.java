package com.shopzone.dto;

import com.shopzone.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderStatusMessage {
    private Long orderId;
    private Long userId;
    private OrderStatus status;
    private String message;
    private OrderDto order;
}
