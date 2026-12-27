package com.smarthospital.appointment.service;

import com.smarthospital.appointment.dto.AppointmentRequest;
import com.smarthospital.appointment.dto.AppointmentResponse;
import com.smarthospital.appointment.dto.AppointmentStatusRequest;
import com.smarthospital.appointment.entity.Appointment;
import com.smarthospital.appointment.repository.AppointmentRepository;
import com.smarthospital.common.enums.AppointmentStatus;
import com.smarthospital.common.enums.Role;
import com.smarthospital.common.enums.LeaveStatus;
import com.smarthospital.leave.repository.DoctorLeaveRepository;
import com.smarthospital.doctor.entity.Doctor;
import com.smarthospital.doctor.repository.DoctorRepository;
import com.smarthospital.exception.DuplicateResourceException;
import com.smarthospital.exception.ResourceNotFoundException;
import com.smarthospital.patient.entity.Patient;
import com.smarthospital.patient.repository.PatientRepository;
import com.smarthospital.user.entity.User;
import com.smarthospital.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final DoctorLeaveRepository doctorLeaveRepository;

    // Patient books an appointment
    @Transactional
    public AppointmentResponse bookAppointment(
            String email,
            AppointmentRequest request
    ) {

        User user = getUserByEmail(email);

        if (user.getRole() != Role.PATIENT) {
            throw new AccessDeniedException(
                    "Only patients can book appointments"
            );
        }

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Complete your patient profile before booking"
                        )
                );

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor not found"
                        )
                );

        if (!doctor.isAvailable()) {
            throw new IllegalStateException(
                    "This doctor is currently unavailable"
            );
        }

        boolean doctorOnLeave =
                doctorLeaveRepository
                        .existsByDoctorIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                                doctor.getId(),
                                LeaveStatus.APPROVED,
                                request.getAppointmentDateTime().toLocalDate(),
                                request.getAppointmentDateTime().toLocalDate()
                        );

        if (doctorOnLeave) {
            throw new IllegalStateException(
                    "Doctor is unavailable on the selected date due to approved leave"
            );
        }
        
        LocalDateTime appointmentTime =
                request.getAppointmentDateTime();

        if (!appointmentTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Appointment must be scheduled in the future"
            );
        }

        boolean alreadyBooked =
                appointmentRepository
                        .existsByDoctorIdAndAppointmentDateTimeAndStatusIn(
                                doctor.getId(),
                                appointmentTime,
                                List.of(
                                        AppointmentStatus.PENDING,
                                        AppointmentStatus.CONFIRMED
                                )
                        );

        if (alreadyBooked) {
            throw new DuplicateResourceException(
                    "Doctor already has an appointment at this time"
            );
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDateTime(appointmentTime)
                .type(request.getType())
                .reason(request.getReason())
                .status(AppointmentStatus.PENDING)
                .build();

        return mapToResponse(
                appointmentRepository.save(appointment)
        );
    }

    // Patient views their own appointments
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMyAppointments(String email) {

        User user = getUserByEmail(email);

        if (user.getRole() != Role.PATIENT) {
            throw new AccessDeniedException(
                    "Only patients can access this endpoint"
            );
        }

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Patient profile not found"
                        )
                );

        return appointmentRepository
                .findByPatientIdOrderByAppointmentDateTimeDesc(
                        patient.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Doctor views appointments assigned to them
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorAppointments(String email) {

        User user = getUserByEmail(email);

        if (user.getRole() != Role.DOCTOR) {
            throw new AccessDeniedException(
                    "Only doctors can access this endpoint"
            );
        }

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor profile not found"
                        )
                );

        return appointmentRepository
                .findByDoctorIdOrderByAppointmentDateTimeAsc(
                        doctor.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Super Admin views all appointments
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointments(String email) {

        User user = getUserByEmail(email);

        if (user.getRole() != Role.SUPER_ADMIN) {
            throw new AccessDeniedException(
                    "Only Super Admin can view all appointments"
            );
        }

        return appointmentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Retrieve an appointment with ownership validation
    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(
            Long appointmentId,
            String email
    ) {

        User user = getUserByEmail(email);

        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Appointment not found"
                        )
                );

        boolean authorized = switch (user.getRole()) {
            case SUPER_ADMIN -> true;
            case PATIENT -> appointment.getPatient()
                    .getUser().getId().equals(user.getId());
            case DOCTOR -> appointment.getDoctor()
                    .getUser().getId().equals(user.getId());
        };

        if (!authorized) {
            throw new AccessDeniedException(
                    "You are not authorized to view this appointment"
            );
        }

        return mapToResponse(appointment);
    }

    // Doctor or Super Admin updates appointment status
    @Transactional
    public AppointmentResponse updateAppointmentStatus(
            Long appointmentId,
            String email,
            AppointmentStatusRequest request
    ) {

        User user = getUserByEmail(email);

        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Appointment not found"
                        )
                );

        if (user.getRole() == Role.DOCTOR) {

            boolean isAssignedDoctor =
                    appointment.getDoctor()
                            .getUser().getId().equals(user.getId());

            if (!isAssignedDoctor) {
                throw new AccessDeniedException(
                        "You can only manage your own appointments"
                );
            }

        } else if (user.getRole() != Role.SUPER_ADMIN) {

            throw new AccessDeniedException(
                    "Only doctors and Super Admin can update appointment status"
            );
        }

        AppointmentStatus newStatus = request.getStatus();

        if (newStatus == AppointmentStatus.PENDING
                || newStatus == AppointmentStatus.RESCHEDULED) {
            throw new IllegalArgumentException(
                    "This status cannot be assigned through this endpoint"
            );
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED
                || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Completed or cancelled appointments cannot be changed"
            );
        }

        if (newStatus == AppointmentStatus.CANCELLED) {

            if (request.getCancellationReason() == null
                    || request.getCancellationReason().isBlank()) {
                throw new IllegalArgumentException(
                        "Cancellation reason is required"
                );
            }

            appointment.setCancellationReason(
                    request.getCancellationReason().trim()
            );
        }

        appointment.setStatus(newStatus);

        return mapToResponse(
                appointmentRepository.save(appointment)
        );
    }

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );
    }

    private AppointmentResponse mapToResponse(
            Appointment appointment
    ) {

        return AppointmentResponse.builder()
                .appointmentId(appointment.getId())
                .patientId(appointment.getPatient().getId())
                .patientName(
                        appointment.getPatient()
                                .getUser().getFullName()
                )
                .doctorId(appointment.getDoctor().getId())
                .doctorName(
                        appointment.getDoctor()
                                .getUser().getFullName()
                )
                .specialization(
                        appointment.getDoctor().getSpecialization()
                )
                .appointmentDateTime(
                        appointment.getAppointmentDateTime()
                )
                .status(appointment.getStatus())
                .type(appointment.getType())
                .reason(appointment.getReason())
                .cancellationReason(
                        appointment.getCancellationReason()
                )
                .createdAt(appointment.getCreatedAt())
                .build();
    }
}