package com.smarthospital.appointment.controller;

import com.smarthospital.appointment.dto.AppointmentRequest;
import com.smarthospital.appointment.dto.AppointmentResponse;
import com.smarthospital.appointment.dto.AppointmentStatusRequest;
import com.smarthospital.appointment.service.AppointmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    // Patient books an appointment
    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<AppointmentResponse> bookAppointment(
            Authentication authentication,
            @Valid @RequestBody AppointmentRequest request
    ) {

        AppointmentResponse response =
                appointmentService.bookAppointment(
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Patient views own appointments
    @GetMapping("/my-appointments")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<AppointmentResponse>> getMyAppointments(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                appointmentService.getMyAppointments(
                        authentication.getName()
                )
        );
    }

    // Doctor views assigned appointments
    @GetMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<AppointmentResponse>> getDoctorAppointments(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                appointmentService.getDoctorAppointments(
                        authentication.getName()
                )
        );
    }

    // Super Admin views all appointments
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<AppointmentResponse>> getAllAppointments(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                appointmentService.getAllAppointments(
                        authentication.getName()
                )
        );
    }

    // Retrieve one appointment - ownership checked in service
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AppointmentResponse> getAppointmentById(
            @PathVariable Long id,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                appointmentService.getAppointmentById(
                        id,
                        authentication.getName()
                )
        );
    }

    // Doctor or Super Admin updates appointment status
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DOCTOR', 'SUPER_ADMIN')")
    public ResponseEntity<AppointmentResponse> updateAppointmentStatus(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody AppointmentStatusRequest request
    ) {

        return ResponseEntity.ok(
                appointmentService.updateAppointmentStatus(
                        id,
                        authentication.getName(),
                        request
                )
        );
    }
}