package com.dinepilot.billingservice.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CreateInvoiceRequest {

    @NotBlank
    private String orderId;

    @NotBlank
    private String customerId;

    @NotNull
    @Positive
    private BigDecimal amount;
}
