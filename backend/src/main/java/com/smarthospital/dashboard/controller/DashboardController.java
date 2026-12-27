
package com.smarthospital.dashboard.controller;

import com.smarthospital.dashboard.dto.AdminDashboardResponse;
import com.smarthospital.dashboard.dto.DoctorDashboardResponse;
import com.smarthospital.dashboard.dto.PatientDashboardResponse;
import com.smarthospital.dashboard.service.DashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    // Super Admin Dashboard
    @GetMapping("/admin")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<AdminDashboardResponse> getAdminDashboard(
            Authentication authentication) {

        return ResponseEntity.ok(
                dashboardService.getAdminDashboard(
                        authentication.getName()));
    }

    // Doctor Dashboard
    @GetMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<DoctorDashboardResponse> getDoctorDashboard(
            Authentication authentication) {

        return ResponseEntity.ok(
                dashboardService.getDoctorDashboard(
                        authentication.getName()));
    }

    // Patient Dashboard
    @GetMapping("/patient")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<PatientDashboardResponse> getPatientDashboard(
            Authentication authentication) {

        return ResponseEntity.ok(
                dashboardService.getPatientDashboard(
                        authentication.getName()));
    }
}
