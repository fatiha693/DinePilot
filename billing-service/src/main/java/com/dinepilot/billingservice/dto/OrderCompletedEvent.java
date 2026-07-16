package com.dinepilot.billingservice.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Contract with the order-service producer - confirm field names/types with that owner before relying on this.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCompletedEvent {

    private String orderId;
    private String customerId;
    private BigDecimal total;
}
