package com.shopzone.service;

import com.shopzone.dto.NotificationDto;
import com.shopzone.dto.OrderStatusMessage;
import com.shopzone.dto.StockUpdateMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void broadcastStockUpdate(StockUpdateMessage message) {
        messagingTemplate.convertAndSend("/topic/stock", message);
    }

    public void sendOrderUpdate(Long userId, OrderStatusMessage message) {
        messagingTemplate.convertAndSend("/topic/orders/" + userId, message);
        messagingTemplate.convertAndSend("/topic/orders/admin", message);
    }

    public void sendNotification(Long userId, NotificationDto notification) {
        messagingTemplate.convertAndSend("/topic/notifications/" + userId, notification);
    }
}
