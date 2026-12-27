
package com.smarthospital.leave.service;

import com.smarthospital.common.enums.LeaveStatus;
import com.smarthospital.doctor.entity.Doctor;
import com.smarthospital.doctor.repository.DoctorRepository;
import com.smarthospital.leave.dto.LeaveRequest;
import com.smarthospital.leave.dto.LeaveResponse;
import com.smarthospital.leave.dto.LeaveStatusRequest;
import com.smarthospital.leave.entity.DoctorLeave;
import com.smarthospital.leave.repository.DoctorLeaveRepository;
import com.smarthospital.user.entity.User;
import com.smarthospital.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DoctorLeaveService {

    private final DoctorLeaveRepository leaveRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    // Doctor applies for leave
    public LeaveResponse applyForLeave(
            String email,
            LeaveRequest request) {

        User user = getUser(email);

        if (!user.getRole().name().equals("DOCTOR")) {
            throw new IllegalStateException(
                    "Only doctors can apply for leave");
        }

        Doctor doctor = getDoctor(user.getId());

        LocalDate today = LocalDate.now();

        if (request.getStartDate().isBefore(today)) {
            throw new IllegalArgumentException(
                    "Leave start date cannot be in the past");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException(
                    "Leave end date cannot be before start date");
        }

        boolean overlappingLeave =
                leaveRepository
                    .existsByDoctorIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        doctor.getId(),
                        List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED),
                        request.getEndDate(),
                        request.getStartDate()
                    );

        if (overlappingLeave) {
            throw new IllegalStateException(
                    "An overlapping pending or approved leave already exists");
        }

        DoctorLeave leave = DoctorLeave.builder()
                .doctor(doctor)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .reason(request.getReason())
                .status(LeaveStatus.PENDING)
                .build();

        return mapToResponse(leaveRepository.save(leave));
    }

    // Doctor views their own leave requests
    @Transactional(readOnly = true)
    public List<LeaveResponse> getMyLeaves(String email) {

        User user = getUser(email);

        if (!user.getRole().name().equals("DOCTOR")) {
            throw new IllegalStateException(
                    "Only doctors can view their leave requests");
        }

        Doctor doctor = getDoctor(user.getId());

        return leaveRepository
                .findByDoctorIdOrderByCreatedAtDesc(doctor.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Super Admin views all leave requests
    @Transactional(readOnly = true)
    public List<LeaveResponse> getAllLeaves(String email) {

        User user = getUser(email);

        if (!user.getRole().name().equals("SUPER_ADMIN")) {
            throw new IllegalStateException(
                    "Only Super Admin can view all leave requests");
        }

        return leaveRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Super Admin approves or rejects leave
    public LeaveResponse reviewLeave(
            Long leaveId,
            String email,
            LeaveStatusRequest request) {

        User user = getUser(email);

        if (!user.getRole().name().equals("SUPER_ADMIN")) {
            throw new IllegalStateException(
                    "Only Super Admin can review leave requests");
        }

        DoctorLeave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Leave request not found"));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending leave requests can be reviewed");
        }

        if (Boolean.TRUE.equals(request.getApproved())) {

            boolean anotherApprovedLeave =
                    leaveRepository
                        .existsByDoctorIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                            leave.getDoctor().getId(),
                            LeaveStatus.APPROVED,
                            leave.getEndDate(),
                            leave.getStartDate()
                        );

            if (anotherApprovedLeave) {
                throw new IllegalStateException(
                        "This leave overlaps an already approved leave");
            }

            leave.setStatus(LeaveStatus.APPROVED);

        } else {

            leave.setStatus(LeaveStatus.REJECTED);
        }

        leave.setAdminRemarks(request.getAdminRemarks());

        return mapToResponse(leaveRepository.save(leave));
    }

    // Doctor cancels their own pending leave
    public LeaveResponse cancelLeave(Long leaveId, String email) {

        User user = getUser(email);

        if (!user.getRole().name().equals("DOCTOR")) {
            throw new IllegalStateException(
                    "Only doctors can cancel their leave requests");
        }

        Doctor doctor = getDoctor(user.getId());

        DoctorLeave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Leave request not found"));

        if (!leave.getDoctor().getId().equals(doctor.getId())) {
            throw new IllegalStateException(
                    "You cannot cancel another doctor's leave");
        }

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending leave requests can be cancelled");
        }

        leave.setStatus(LeaveStatus.CANCELLED);

        return mapToResponse(leaveRepository.save(leave));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }

    private Doctor getDoctor(Long userId) {
        return doctorRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Doctor profile not found"));
    }

    private LeaveResponse mapToResponse(DoctorLeave leave) {

        return LeaveResponse.builder()
                .leaveId(leave.getId())
                .doctorId(leave.getDoctor().getId())
                .doctorName(
                        leave.getDoctor().getUser().getFullName())
                .specialization(
                        leave.getDoctor().getSpecialization())
                .startDate(leave.getStartDate())
                .endDate(leave.getEndDate())
                .reason(leave.getReason())
                .status(leave.getStatus())
                .adminRemarks(leave.getAdminRemarks())
                .createdAt(leave.getCreatedAt())
                .updatedAt(leave.getUpdatedAt())
                .build();
    }
}
