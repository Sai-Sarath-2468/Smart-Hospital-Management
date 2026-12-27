package com.smarthospital.patient.controller;

import com.smarthospital.patient.dto.PatientProfileRequest;
import com.smarthospital.patient.dto.PatientResponse;
import com.smarthospital.patient.service.PatientService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATIENT')")
public class PatientController {

    private final PatientService patientService;

    @PostMapping("/profile")
    public ResponseEntity<PatientResponse> createProfile(
            Authentication authentication,
            @Valid @RequestBody PatientProfileRequest request
    ) {

        PatientResponse response =
                patientService.createProfile(
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<PatientResponse> getMyProfile(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                patientService.getMyProfile(authentication.getName())
        );
    }

    @PutMapping("/profile")
    public ResponseEntity<PatientResponse> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody PatientProfileRequest request
    ) {

        return ResponseEntity.ok(
                patientService.updateMyProfile(
                        authentication.getName(),
                        request
                )
        );
    }
}