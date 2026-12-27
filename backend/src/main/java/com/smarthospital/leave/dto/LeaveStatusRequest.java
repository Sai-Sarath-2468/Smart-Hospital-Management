package com.smarthospital.leave.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LeaveStatusRequest {

    @NotNull(message = "Leave status is required")
    private Boolean approved;

    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String adminRemarks;
}