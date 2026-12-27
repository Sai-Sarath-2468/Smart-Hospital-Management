
package com.smarthospital.leave.controller;

import com.smarthospital.leave.dto.LeaveRequest;
import com.smarthospital.leave.dto.LeaveResponse;
import com.smarthospital.leave.dto.LeaveStatusRequest;
import com.smarthospital.leave.service.DoctorLeaveService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/doctor-leaves")
@RequiredArgsConstructor
public class DoctorLeaveController {

    private final DoctorLeaveService doctorLeaveService;

    // Doctor applies for leave
    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<LeaveResponse> applyForLeave(
            @Valid @RequestBody LeaveRequest request,
            Authentication authentication) {

        LeaveResponse response =
                doctorLeaveService.applyForLeave(
                        authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Doctor views their own leave requests
    @GetMapping("/my-leaves")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<LeaveResponse>> getMyLeaves(
            Authentication authentication) {

        return ResponseEntity.ok(
                doctorLeaveService.getMyLeaves(
                        authentication.getName()));
    }

    // Super Admin views all leave requests
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<LeaveResponse>> getAllLeaves(
            Authentication authentication) {

        return ResponseEntity.ok(
                doctorLeaveService.getAllLeaves(
                        authentication.getName()));
    }

    // Super Admin approves or rejects leave
    @PatchMapping("/{leaveId}/review")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<LeaveResponse> reviewLeave(
            @PathVariable Long leaveId,
            @Valid @RequestBody LeaveStatusRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                doctorLeaveService.reviewLeave(
                        leaveId,
                        authentication.getName(),
                        request));
    }

    // Doctor cancels their pending leave request
    @PatchMapping("/{leaveId}/cancel")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<LeaveResponse> cancelLeave(
            @PathVariable Long leaveId,
            Authentication authentication) {

        return ResponseEntity.ok(
                doctorLeaveService.cancelLeave(
                        leaveId,
                        authentication.getName()));
    }
}
