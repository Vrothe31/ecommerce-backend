package com.shopzone.service;

import com.shopzone.dto.*;
import com.shopzone.model.*;
import com.shopzone.repository.OrderRepository;
import com.shopzone.repository.ProductRepository;
import com.shopzone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final WebSocketService webSocketService;
    private final CouponService couponService;
    private final AddressService addressService;
    private final NotificationService notificationService;
    private final CartService cartService;

    @Transactional
    public OrderDto placeOrder(Long userId, PlaceOrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PENDING)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.PENDING)
                .items(new ArrayList<>())
                .build();

        applyShipping(order, userId, request);
        BigDecimal total = processItems(order, request.getItems());
        applyCoupon(order, request.getCouponCode(), total);

        Order saved = orderRepository.save(order);
        cartService.clearCart(userId);

        notificationService.notify(userId, "Order Placed",
                "Your order #" + saved.getId() + " has been placed successfully.", "ORDER");

        if (request.getPaymentMethod() == PaymentMethod.COD) {
            saved.setStatus(OrderStatus.CONFIRMED);
            saved.setPaymentStatus(PaymentStatus.SUCCESS);
            orderRepository.save(saved);
        }

        webSocketService.sendOrderUpdate(userId, new OrderStatusMessage(
                saved.getId(), userId, saved.getStatus(),
                "Order #" + saved.getId() + " placed successfully!"));

        checkLowStock();
        return toDto(saved);
    }

    public List<OrderDto> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDto).toList();
    }

    public OrderDto getOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return toDto(order);
    }

    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public OrderDto updateStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);

        if (status == OrderStatus.REFUNDED) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }

        Order saved = orderRepository.save(order);
        Long userId = order.getUser().getId();

        notificationService.notify(userId, "Order Update",
                "Order #" + saved.getId() + " is now " + status.name(), "ORDER");

        webSocketService.sendOrderUpdate(userId, new OrderStatusMessage(
                saved.getId(), userId, saved.getStatus(),
                "Order #" + saved.getId() + " is now " + status.name()));

        return toDto(saved);
    }

    @Transactional
    public OrderDto cancelOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.OUT_FOR_DELIVERY
                || order.getStatus() == OrderStatus.DELIVERED) {
            throw new RuntimeException("Cannot cancel order at this stage");
        }

        restoreStock(order);
        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);

        notificationService.notify(userId, "Order Cancelled",
                "Order #" + orderId + " has been cancelled.", "ORDER");

        webSocketService.sendOrderUpdate(userId, new OrderStatusMessage(
                saved.getId(), userId, saved.getStatus(),
                "Order #" + saved.getId() + " cancelled"));

        return toDto(saved);
    }

    @Transactional
    public OrderDto returnOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new RuntimeException("Only delivered orders can be returned");
        }

        restoreStock(order);
        order.setStatus(OrderStatus.RETURNED);
        Order saved = orderRepository.save(order);

        notificationService.notify(userId, "Return Initiated",
                "Return for Order #" + orderId + " has been initiated.", "ORDER");

        return toDto(saved);
    }

    @Transactional
    public OrderDto refundOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(OrderStatus.REFUNDED);
        order.setPaymentStatus(PaymentStatus.REFUNDED);
        Order saved = orderRepository.save(order);

        notificationService.notify(order.getUser().getId(), "Refund Processed",
                "Refund for Order #" + orderId + " has been processed.", "PAYMENT");

        return toDto(saved);
    }

    private void applyShipping(Order order, Long userId, PlaceOrderRequest request) {
        if (request.getAddressId() != null) {
            Address address = addressService.getAddressForOrder(userId, request.getAddressId());
            order.setShippingName(address.getName());
            order.setShippingPhone(address.getPhone());
            order.setShippingAddress(address.getAddressLine());
            order.setShippingCity(address.getCity());
            order.setShippingState(address.getState());
            order.setShippingPincode(address.getPincode());
        } else if (request.getShippingName() != null) {
            order.setShippingName(request.getShippingName());
            order.setShippingPhone(request.getShippingPhone());
            order.setShippingAddress(request.getShippingAddress());
            order.setShippingCity(request.getShippingCity());
            order.setShippingState(request.getShippingState());
            order.setShippingPincode(request.getShippingPincode());
        }
    }

    private BigDecimal processItems(Order order, List<OrderItemRequest> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest itemReq : items) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemReq.getProductId()));

            if (product.getStock() < itemReq.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + product.getName());
            }

            product.setStock(product.getStock() - itemReq.getQuantity());
            product.setSoldCount(product.getSoldCount() + itemReq.getQuantity());
            productRepository.save(product);

            webSocketService.broadcastStockUpdate(new StockUpdateMessage(
                    product.getId(), product.getStock(), product.getName()));

            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(lineTotal);

            order.getItems().add(OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .price(product.getPrice())
                    .build());
        }
        order.setTotalAmount(total);
        return total;
    }

    private void applyCoupon(Order order, String couponCode, BigDecimal total) {
        if (couponCode != null && !couponCode.isBlank()) {
            BigDecimal discount = couponService.applyCoupon(couponCode, total);
            order.setDiscountAmount(discount);
            order.setCouponCode(couponCode.toUpperCase());
            order.setTotalAmount(total.subtract(discount));
        }
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            product.setSoldCount(Math.max(0, product.getSoldCount() - item.getQuantity()));
            productRepository.save(product);
            webSocketService.broadcastStockUpdate(new StockUpdateMessage(
                    product.getId(), product.getStock(), product.getName()));
        }
    }

    private void checkLowStock() {
        productRepository.findLowStockProducts().forEach(product -> {
            notificationService.notify(1L, "Low Stock Alert",
                    product.getName() + " has only " + product.getStock() + " items left.", "STOCK");
        });
    }

    private OrderDto toDto(Order order) {
        List<OrderItemDto> items = order.getItems().stream()
                .map(i -> OrderItemDto.builder()
                        .productId(i.getProduct().getId())
                        .productName(i.getProduct().getName())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .build())
                .toList();

        return OrderDto.builder()
                .id(order.getId())
                .totalAmount(order.getTotalAmount())
                .discountAmount(order.getDiscountAmount())
                .couponCode(order.getCouponCode())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .shippingName(order.getShippingName())
                .shippingPhone(order.getShippingPhone())
                .shippingAddress(order.getShippingAddress())
                .shippingCity(order.getShippingCity())
                .shippingState(order.getShippingState())
                .shippingPincode(order.getShippingPincode())
                .createdAt(order.getCreatedAt())
                .items(items)
                .userName(order.getUser().getName())
                .userEmail(order.getUser().getEmail())
                .build();
    }
}
