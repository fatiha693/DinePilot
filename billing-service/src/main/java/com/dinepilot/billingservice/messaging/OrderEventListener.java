package com.dinepilot.billingservice.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.dinepilot.billingservice.dto.OrderCompletedEvent;
import com.dinepilot.billingservice.service.InvoiceService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final InvoiceService invoiceService;

    @RabbitListener(queues = RabbitConfig.ORDER_COMPLETED_QUEUE)
    public void handleOrderCompleted(OrderCompletedEvent event) {
        log.info("Received order.completed event for order {}", event.getOrderId());
        invoiceService.generateFromOrderEvent(event);
    }
}
