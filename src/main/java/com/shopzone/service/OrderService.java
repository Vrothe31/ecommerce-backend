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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final int DEFAULT_DELIVERY_DAYS = 5;

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final WebSocketService webSocketService;

    @Transactional
    public OrderDto placeOrder(Long userId, PlaceOrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PENDING)
                .deliveryAddress(toEntity(request.getDeliveryAddress()))
                .estimatedDeliveryDate(LocalDate.now().plusDays(DEFAULT_DELIVERY_DAYS))
                .items(new ArrayList<>())
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemReq.getProductId()));

            if (product.getStock() < itemReq.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + product.getName());
            }

            product.setStock(product.getStock() - itemReq.getQuantity());
            productRepository.save(product);

            webSocketService.broadcastStockUpdate(new StockUpdateMessage(
                    product.getId(), product.getStock(), product.getName()
            ));

            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(lineTotal);

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .price(product.getPrice())
                    .build();
            order.getItems().add(item);
        }

        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);

        OrderDto dto = toDto(saved);
        webSocketService.sendOrderUpdate(userId, new OrderStatusMessage(
                saved.getId(), userId, saved.getStatus(),
                "Order #" + saved.getId() + " placed successfully! Expected by "
                        + saved.getEstimatedDeliveryDate(),
                dto
        ));

        return dto;
    }

    public List<OrderDto> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDto).toList();
    }

    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public OrderDto updateStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        Order saved = orderRepository.save(order);

        OrderDto dto = toDto(saved);
        Long userId = order.getUser().getId();
        webSocketService.sendOrderUpdate(userId, new OrderStatusMessage(
                saved.getId(), userId, saved.getStatus(),
                "Order #" + saved.getId() + " is now " + status.name(),
                dto
        ));

        return dto;
    }

    @Transactional
    public OrderDto assignDelivery(Long orderId, AssignDeliveryRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setDeliveryAgentName(request.getAgentName());
        order.setDeliveryAgentPhone(request.getAgentPhone());
        if (request.getEstimatedDeliveryDate() != null) {
            order.setEstimatedDeliveryDate(request.getEstimatedDeliveryDate());
        }
        Order saved = orderRepository.save(order);

        OrderDto dto = toDto(saved);
        Long userId = order.getUser().getId();
        webSocketService.sendOrderUpdate(userId, new OrderStatusMessage(
                saved.getId(), userId, saved.getStatus(),
                "Order #" + saved.getId() + " assigned to " + request.getAgentName()
                        + ", arriving by " + saved.getEstimatedDeliveryDate(),
                dto
        ));

        return dto;
    }

    private DeliveryAddress toEntity(DeliveryAddressDto dto) {
        if (dto == null) {
            return null;
        }
        return DeliveryAddress.builder()
                .fullName(dto.getFullName())
                .phone(dto.getPhone())
                .line1(dto.getLine1())
                .city(dto.getCity())
                .state(dto.getState())
                .pincode(dto.getPincode())
                .build();
    }

    private DeliveryAddressDto toDto(DeliveryAddress address) {
        if (address == null) {
            return null;
        }
        return DeliveryAddressDto.builder()
                .fullName(address.getFullName())
                .phone(address.getPhone())
                .line1(address.getLine1())
                .city(address.getCity())
                .state(address.getState())
                .pincode(address.getPincode())
                .build();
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
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .deliveryAddress(toDto(order.getDeliveryAddress()))
                .estimatedDeliveryDate(order.getEstimatedDeliveryDate())
                .deliveryAgentName(order.getDeliveryAgentName())
                .deliveryAgentPhone(order.getDeliveryAgentPhone())
                .items(items)
                .build();
    }
}
