
package com.smarthospital.payment.service;

import com.smarthospital.appointment.entity.Appointment;
import com.smarthospital.appointment.repository.AppointmentRepository;

import com.smarthospital.common.enums.PaymentStatus;

import com.smarthospital.patient.repository.PatientRepository;

import com.smarthospital.payment.dto.PaymentRequest;
import com.smarthospital.payment.dto.PaymentResponse;
import com.smarthospital.payment.dto.PaymentStatusRequest;

import com.smarthospital.payment.entity.Payment;
import com.smarthospital.payment.repository.PaymentRepository;

import com.smarthospital.user.entity.User;
import com.smarthospital.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    // Patient initiates payment
    public PaymentResponse initiatePayment(
            String email,
            PaymentRequest request) {

        User user = getUser(email);

        if (!user.getRole().name().equals("PATIENT")) {
            throw new IllegalStateException(
                    "Only patients can initiate payments");
        }

        Appointment appointment = appointmentRepository
                .findById(request.getAppointmentId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found"));

        // Verify appointment ownership
        if (!appointment.getPatient().getUser().getId()
                .equals(user.getId())) {

            throw new IllegalStateException(
                    "You cannot pay for another patient's appointment");
        }

        // Prevent duplicate payment records
        if (paymentRepository.existsByAppointmentId(appointment.getId())) {
            throw new IllegalStateException(
                    "Payment record already exists for this appointment");
        }

        // Get consultation fee from assigned doctor
        BigDecimal amount =
                appointment.getDoctor().getConsultationFee();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(
                    "Invalid consultation fee configured for this doctor");
        }

        Payment payment = Payment.builder()
                .appointment(appointment)
                .amount(amount)
                .paymentMethod(request.getPaymentMethod())
                .status(PaymentStatus.PENDING)
                .description("Appointment consultation payment")
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        return mapToResponse(savedPayment);
    }

    // Patient views payment history
    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(String email) {

        User user = getUser(email);

        if (!user.getRole().name().equals("PATIENT")) {
            throw new IllegalStateException(
                    "Only patients can view their payment history");
        }

        Long patientId = getPatientId(user);

        return paymentRepository
                .findByAppointmentPatientIdOrderByCreatedAtDesc(patientId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Super Admin views all payments
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments(String email) {

        User user = getUser(email);

        if (!user.getRole().name().equals("SUPER_ADMIN")) {
            throw new IllegalStateException(
                    "Only Super Admin can view all payments");
        }

        return paymentRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get individual payment with ownership checks
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(
            Long paymentId, String email) {

        User user = getUser(email);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment not found"));

        String role = user.getRole().name();

        if (role.equals("PATIENT")) {

            if (!payment.getAppointment().getPatient()
                    .getUser().getId().equals(user.getId())) {

                throw new IllegalStateException(
                        "You cannot access another patient's payment");
            }

        } else if (!role.equals("SUPER_ADMIN")) {

            throw new IllegalStateException("Access denied");
        }

        return mapToResponse(payment);
    }

    // Super Admin manually updates payment status
    public PaymentResponse updatePaymentStatus(
            Long paymentId,
            String email,
            PaymentStatusRequest request) {

        User user = getUser(email);

        if (!user.getRole().name().equals("SUPER_ADMIN")) {
            throw new IllegalStateException(
                    "Only Super Admin can update payment status");
        }

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment not found"));

        PaymentStatus newStatus = request.getStatus();

        if (newStatus == PaymentStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Payment cannot be changed back to PENDING");
        }

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending payments can be updated");
        }

        payment.setStatus(newStatus);

        if (newStatus == PaymentStatus.SUCCESS) {
            payment.setPaidAt(LocalDateTime.now());
        }

        if (request.getTransactionReference() != null
                && !request.getTransactionReference().isBlank()) {

            payment.setTransactionReference(
                    request.getTransactionReference());
        }

        return mapToResponse(paymentRepository.save(payment));
    }

    // Find user by email
    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }

    // Find patient profile using user ID
    private Long getPatientId(User user) {

        return patientRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Patient profile not found"))
                .getId();
    }

    // Convert Payment entity into response DTO
    private PaymentResponse mapToResponse(Payment payment) {

        Appointment appointment = payment.getAppointment();

        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .appointmentId(appointment.getId())

                .patientId(appointment.getPatient().getId())
                .patientName(
                        appointment.getPatient()
                                .getUser().getFullName())

                .doctorId(appointment.getDoctor().getId())
                .doctorName(
                        appointment.getDoctor()
                                .getUser().getFullName())

                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())

                .transactionReference(
                        payment.getTransactionReference())
                .description(payment.getDescription())

                .paidAt(payment.getPaidAt())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
