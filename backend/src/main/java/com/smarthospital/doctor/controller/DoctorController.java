package com.smarthospital.doctor.controller;

import com.smarthospital.doctor.dto.DoctorCreateRequest;
import com.smarthospital.doctor.dto.DoctorRequest;
import com.smarthospital.doctor.dto.DoctorResponse;
import com.smarthospital.doctor.service.DoctorService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    // Create a doctor - Super Admin only
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<DoctorResponse> createDoctor(
            @Valid @RequestBody DoctorCreateRequest request
    ) {

        DoctorResponse response =
                doctorService.createDoctor(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all doctors - Authenticated users
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DoctorResponse>> getAllDoctors() {

        return ResponseEntity.ok(
                doctorService.getAllDoctors()
        );
    }

    // Get a doctor by ID - Authenticated users
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DoctorResponse> getDoctorById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                doctorService.getDoctorById(id)
        );
    }

    // Update a doctor - Super Admin only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<DoctorResponse> updateDoctor(
            @PathVariable Long id,
            @Valid @RequestBody DoctorRequest request
    ) {

        return ResponseEntity.ok(
                doctorService.updateDoctor(id, request)
        );
    }

    // Get logged-in doctor's own profile
    @GetMapping("/my-profile")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<DoctorResponse> getMyProfile(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                doctorService.getMyProfile(
                        authentication.getName()
                )
        );
    }
}