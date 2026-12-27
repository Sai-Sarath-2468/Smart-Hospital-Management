package com.smarthospital.payment.dto;

import com.smarthospital.common.enums.PaymentMethod;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentRequest {

    @NotNull(message = "Appointment ID is required")
    private Long appointmentId;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;
}