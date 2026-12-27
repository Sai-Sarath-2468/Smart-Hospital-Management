package com.smarthospital.appointment.dto;

import com.smarthospital.common.enums.AppointmentStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class AppointmentStatusRequest {

    @NotNull(message = "Appointment status is required")
    private AppointmentStatus status;

    @Size(max = 1000, message = "Cancellation reason cannot exceed 1000 characters")
    private String cancellationReason;
}