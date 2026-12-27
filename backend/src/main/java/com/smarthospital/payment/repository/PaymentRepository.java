
package com.smarthospital.payment.repository;

import com.smarthospital.payment.entity.Payment;
import com.smarthospital.common.enums.PaymentStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByAppointmentId(Long appointmentId);

    List<Payment> findByAppointmentPatientIdOrderByCreatedAtDesc(
            Long patientId);

    List<Payment> findAllByOrderByCreatedAtDesc();

    boolean existsByAppointmentId(Long appointmentId);

    List<Payment> findByStatus(PaymentStatus status);
}
