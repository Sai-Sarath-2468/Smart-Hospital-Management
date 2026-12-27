package com.smarthospital.payment.dto;

import com.smarthospital.common.enums.PaymentMethod;
import com.smarthospital.common.enums.PaymentStatus;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PaymentResponse {

    private Long paymentId;

    private Long appointmentId;

    private Long patientId;
    private String patientName;

    private Long doctorId;
    private String doctorName;

    private BigDecimal amount;

    private PaymentMethod paymentMethod;
    private PaymentStatus status;

    private String transactionReference;
    private String description;

    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}