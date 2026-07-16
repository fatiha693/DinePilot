package com.dinepilot.billingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentConfirmedEvent {

    private String orderId;
    private Long invoiceId;
    private String status;
}
