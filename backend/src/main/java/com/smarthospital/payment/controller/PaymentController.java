
package com.smarthospital.payment.controller;

import com.smarthospital.payment.dto.PaymentRequest;
import com.smarthospital.payment.dto.PaymentResponse;
import com.smarthospital.payment.dto.PaymentStatusRequest;
import com.smarthospital.payment.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // Patient initiates payment
    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<PaymentResponse> initiatePayment(
            @Valid @RequestBody PaymentRequest request,
            Authentication authentication) {

        PaymentResponse response =
                paymentService.initiatePayment(
                        authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Patient views payment history
    @GetMapping("/my-payments")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<PaymentResponse>> getMyPayments(
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.getMyPayments(
                        authentication.getName()));
    }

    // Super Admin views all payments
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<PaymentResponse>> getAllPayments(
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.getAllPayments(
                        authentication.getName()));
    }

    // Patient or Super Admin views individual payment
    @GetMapping("/{paymentId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'SUPER_ADMIN')")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long paymentId,
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(
                        paymentId, authentication.getName()));
    }

    // Super Admin manually updates payment status
    @PatchMapping("/{paymentId}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<PaymentResponse> updatePaymentStatus(
            @PathVariable Long paymentId,
            @Valid @RequestBody PaymentStatusRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.updatePaymentStatus(
                        paymentId,
                        authentication.getName(),
                        request));
    }
}
