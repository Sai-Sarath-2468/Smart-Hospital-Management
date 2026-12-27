
package com.smarthospital.prescription.controller;

import com.smarthospital.prescription.dto.PrescriptionRequest;
import com.smarthospital.prescription.dto.PrescriptionResponse;
import com.smarthospital.prescription.service.PrescriptionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    // Doctor creates a prescription
    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<PrescriptionResponse> createPrescription(
            @Valid @RequestBody PrescriptionRequest request,
            Authentication authentication) {

        PrescriptionResponse response =
                prescriptionService.createPrescription(
                        authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Patient views their prescriptions
    @GetMapping("/my-prescriptions")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<PrescriptionResponse>> getMyPrescriptions(
            Authentication authentication) {

        return ResponseEntity.ok(
                prescriptionService.getMyPrescriptions(
                        authentication.getName()));
    }

    // Doctor views prescriptions they issued
    @GetMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<PrescriptionResponse>> getDoctorPrescriptions(
            Authentication authentication) {

        return ResponseEntity.ok(
                prescriptionService.getDoctorPrescriptions(
                        authentication.getName()));
    }

    // Super Admin views all prescriptions
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<PrescriptionResponse>> getAllPrescriptions(
            Authentication authentication) {

        return ResponseEntity.ok(
                prescriptionService.getAllPrescriptions(
                        authentication.getName()));
    }

    // Get individual prescription
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'SUPER_ADMIN')")
    public ResponseEntity<PrescriptionResponse> getPrescriptionById(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                prescriptionService.getPrescriptionById(
                        id, authentication.getName()));
    }
}
