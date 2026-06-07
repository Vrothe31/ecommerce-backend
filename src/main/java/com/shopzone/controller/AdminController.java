package com.shopzone.controller;

import com.shopzone.dto.AssignDeliveryRequest;
import com.shopzone.dto.OrderDto;
import com.shopzone.model.OrderStatus;
import com.shopzone.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final OrderService orderService;

    @GetMapping("/orders")
    public ResponseEntity<List<OrderDto>> allOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<OrderDto> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        OrderStatus status = OrderStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }

    @PatchMapping("/orders/{id}/assign")
    public ResponseEntity<OrderDto> assignDelivery(
            @PathVariable Long id,
            @Valid @RequestBody AssignDeliveryRequest request) {
        return ResponseEntity.ok(orderService.assignDelivery(id, request));
    }
}
