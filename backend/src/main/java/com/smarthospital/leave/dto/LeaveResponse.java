package com.smarthospital.leave.dto;

import com.smarthospital.common.enums.LeaveStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class LeaveResponse {

    private Long leaveId;

    private Long doctorId;
    private String doctorName;
    private String specialization;

    private LocalDate startDate;
    private LocalDate endDate;

    private String reason;
    private LeaveStatus status;
    private String adminRemarks;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}