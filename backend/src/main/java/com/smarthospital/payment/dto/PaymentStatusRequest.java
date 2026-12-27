package com.smarthospital.payment.dto;

import com.smarthospital.common.enums.PaymentStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PaymentStatusRequest {

    @NotNull(message = "Payment status is required")
    private PaymentStatus status;

    @Size(max = 255, message = "Transaction reference is too long")
    private String transactionReference;
}