package com.dinepilot.billingservice.service;

import java.time.Instant;
import java.util.NoSuchElementException;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.dinepilot.billingservice.dto.CreateInvoiceRequest;
import com.dinepilot.billingservice.dto.OrderCompletedEvent;
import com.dinepilot.billingservice.dto.PaymentConfirmedEvent;
import com.dinepilot.billingservice.messaging.RabbitConfig;
import com.dinepilot.billingservice.model.Invoice;
import com.dinepilot.billingservice.model.InvoiceStatus;
import com.dinepilot.billingservice.repository.InvoiceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final RabbitTemplate rabbitTemplate;

    public Invoice createInvoice(CreateInvoiceRequest request) {
        Invoice invoice = Invoice.builder()
                .orderId(request.getOrderId())
                .customerId(request.getCustomerId())
                .amount(request.getAmount())
                .status(InvoiceStatus.PENDING)
                .createdAt(Instant.now())
                .build();
        return invoiceRepository.save(invoice);
    }

    public Invoice generateFromOrderEvent(OrderCompletedEvent event) {
        Invoice invoice = Invoice.builder()
                .orderId(event.getOrderId())
                .customerId(event.getCustomerId())
                .amount(event.getTotal())
                .status(InvoiceStatus.PENDING)
                .createdAt(Instant.now())
                .build();
        return invoiceRepository.save(invoice);
    }

    public Invoice getInvoice(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Invoice not found: " + id));
    }

    public Invoice pay(Long id) {
        Invoice invoice = getInvoice(id);
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new IllegalStateException("Invoice already paid");
        }

        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setPaidAt(Instant.now());
        Invoice saved = invoiceRepository.save(invoice);

        PaymentConfirmedEvent event = new PaymentConfirmedEvent(saved.getOrderId(), saved.getId(), "PAID");
        rabbitTemplate.convertAndSend(RabbitConfig.PAYMENT_EXCHANGE, RabbitConfig.PAYMENT_CONFIRMED_ROUTING_KEY, event);

        return saved;
    }
}
