package com.shopzone.controller;

import com.shopzone.dto.AnalyticsDto;
import com.shopzone.dto.CouponDto;
import com.shopzone.dto.OrderDto;
import com.shopzone.model.OrderStatus;
import com.shopzone.service.AnalyticsService;
import com.shopzone.service.CouponService;
import com.shopzone.service.OrderService;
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
    private final AnalyticsService analyticsService;
    private final CouponService couponService;

    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsDto> analytics() {
        return ResponseEntity.ok(analyticsService.getDashboard());
    }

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

    @PostMapping("/orders/{id}/refund")
    public ResponseEntity<OrderDto> refund(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.refundOrder(id));
    }

    @GetMapping("/coupons")
    public ResponseEntity<List<CouponDto>> coupons() {
        return ResponseEntity.ok(couponService.getAll());
    }

    @PostMapping("/coupons")
    public ResponseEntity<CouponDto> createCoupon(@RequestBody CouponDto dto) {
        return ResponseEntity.ok(couponService.create(dto));
    }
}
