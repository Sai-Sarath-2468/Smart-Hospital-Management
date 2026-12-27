
package com.smarthospital.dashboard.service;

import com.smarthospital.appointment.entity.Appointment;
import com.smarthospital.appointment.repository.AppointmentRepository;

import com.smarthospital.common.enums.AppointmentStatus;
import com.smarthospital.common.enums.LeaveStatus;
import com.smarthospital.common.enums.PaymentStatus;

import com.smarthospital.dashboard.dto.AdminDashboardResponse;
import com.smarthospital.dashboard.dto.DoctorDashboardResponse;
import com.smarthospital.dashboard.dto.PatientDashboardResponse;

import com.smarthospital.department.repository.DepartmentRepository;
import com.smarthospital.doctor.entity.Doctor;
import com.smarthospital.doctor.repository.DoctorRepository;

import com.smarthospital.leave.entity.DoctorLeave;
import com.smarthospital.leave.repository.DoctorLeaveRepository;

import com.smarthospital.patient.entity.Patient;
import com.smarthospital.patient.repository.PatientRepository;

import com.smarthospital.payment.entity.Payment;
import com.smarthospital.payment.repository.PaymentRepository;

import com.smarthospital.prescription.repository.PrescriptionRepository;

import com.smarthospital.user.entity.User;
import com.smarthospital.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PaymentRepository paymentRepository;
    private final DoctorLeaveRepository doctorLeaveRepository;

    // Super Admin Dashboard
    public AdminDashboardResponse getAdminDashboard(String email) {

        User user = getUser(email);
        checkRole(user, "SUPER_ADMIN");

        List<Appointment> appointments = appointmentRepository.findAll();
        List<Payment> payments = paymentRepository.findAll();
        List<DoctorLeave> leaves = doctorLeaveRepository.findAll();

        BigDecimal totalRevenue = payments.stream()
                .filter(payment ->
                        payment.getStatus() == PaymentStatus.SUCCESS)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return AdminDashboardResponse.builder()
                .totalPatients(patientRepository.count())
                .totalDoctors(doctorRepository.count())
                .totalDepartments(departmentRepository.count())
                .totalAppointments(appointments.size())

                .pendingAppointments(countAppointments(
                        appointments, AppointmentStatus.PENDING))

                .confirmedAppointments(countAppointments(
                        appointments, AppointmentStatus.CONFIRMED))

                .completedAppointments(countAppointments(
                        appointments, AppointmentStatus.COMPLETED))

                .cancelledAppointments(countAppointments(
                        appointments, AppointmentStatus.CANCELLED))

                .totalPrescriptions(prescriptionRepository.count())
                .totalPayments(payments.size())

                .successfulPayments(countPayments(
                        payments, PaymentStatus.SUCCESS))

                .pendingPayments(countPayments(
                        payments, PaymentStatus.PENDING))

                .totalRevenue(totalRevenue)

                .pendingLeaveRequests(countLeaves(
                        leaves, LeaveStatus.PENDING))

                .approvedLeaveRequests(countLeaves(
                        leaves, LeaveStatus.APPROVED))

                .build();
    }

    // Doctor Dashboard
    public DoctorDashboardResponse getDoctorDashboard(String email) {

        User user = getUser(email);
        checkRole(user, "DOCTOR");

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Doctor profile not found"));

        List<Appointment> appointments =
                appointmentRepository
                        .findByDoctorIdOrderByAppointmentDateTimeAsc(
                                doctor.getId());

        LocalDate today = LocalDate.now();

        long todayAppointments = appointments.stream()
                .filter(appointment ->
                        appointment.getAppointmentDateTime()
                                .toLocalDate().equals(today))
                .count();

        Set<Long> uniquePatients = appointments.stream()
                .map(appointment -> appointment.getPatient().getId())
                .collect(Collectors.toSet());

        return DoctorDashboardResponse.builder()
                .totalAppointments(appointments.size())
                .todayAppointments(todayAppointments)

                .pendingAppointments(countAppointments(
                        appointments, AppointmentStatus.PENDING))

                .confirmedAppointments(countAppointments(
                        appointments, AppointmentStatus.CONFIRMED))

                .completedAppointments(countAppointments(
                        appointments, AppointmentStatus.COMPLETED))

                .cancelledAppointments(countAppointments(
                        appointments, AppointmentStatus.CANCELLED))

                .totalPatients(uniquePatients.size())
                .build();
    }

    // Patient Dashboard
    public PatientDashboardResponse getPatientDashboard(String email) {

        User user = getUser(email);
        checkRole(user, "PATIENT");

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Patient profile not found"));

        List<Appointment> appointments =
                appointmentRepository
                        .findByPatientIdOrderByAppointmentDateTimeDesc(
                                patient.getId());

        List<Payment> payments = paymentRepository
                .findByAppointmentPatientIdOrderByCreatedAtDesc(
                        patient.getId());

        LocalDateTime now = LocalDateTime.now();

        long upcomingAppointments = appointments.stream()
                .filter(appointment ->
                        appointment.getAppointmentDateTime().isAfter(now))
                .filter(appointment ->
                        appointment.getStatus() == AppointmentStatus.PENDING
                        || appointment.getStatus() == AppointmentStatus.CONFIRMED)
                .count();

        BigDecimal totalAmountPaid = payments.stream()
                .filter(payment ->
                        payment.getStatus() == PaymentStatus.SUCCESS)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return PatientDashboardResponse.builder()
                .totalAppointments(appointments.size())
                .upcomingAppointments(upcomingAppointments)

                .completedAppointments(countAppointments(
                        appointments, AppointmentStatus.COMPLETED))

                .cancelledAppointments(countAppointments(
                        appointments, AppointmentStatus.CANCELLED))

                .totalPrescriptions(
                        prescriptionRepository
                                .findByPatientIdOrderByCreatedAtDesc(
                                        patient.getId()).size())

                .totalPayments(payments.size())

                .successfulPayments(countPayments(
                        payments, PaymentStatus.SUCCESS))

                .pendingPayments(countPayments(
                        payments, PaymentStatus.PENDING))

                .totalAmountPaid(totalAmountPaid)
                .build();
    }

    // Find user by email
    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }

    // Validate role
    private void checkRole(User user, String expectedRole) {

        if (!user.getRole().name().equals(expectedRole)) {
            throw new IllegalStateException(
                    "You are not authorized to access this dashboard");
        }
    }

    // Count appointments by status
    private long countAppointments(
            List<Appointment> appointments,
            AppointmentStatus status) {

        return appointments.stream()
                .filter(appointment ->
                        appointment.getStatus() == status)
                .count();
    }

    // Count payments by status
    private long countPayments(
            List<Payment> payments,
            PaymentStatus status) {

        return payments.stream()
                .filter(payment ->
                        payment.getStatus() == status)
                .count();
    }

    // Count leave requests by status
    private long countLeaves(
            List<DoctorLeave> leaves,
            LeaveStatus status) {

        return leaves.stream()
                .filter(leave ->
                        leave.getStatus() == status)
                .count();
    }
}
