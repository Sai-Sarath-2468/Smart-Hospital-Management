package com.smarthospital.appointment.dto;

import com.smarthospital.common.enums.AppointmentType;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppointmentRequest {

    @NotNull(message = "Doctor ID is required")
    private Long doctorId;

    @NotNull(message = "Appointment date and time are required")
    @Future(message = "Appointment must be scheduled in the future")
    private LocalDateTime appointmentDateTime;

    @NotNull(message = "Appointment type is required")
    private AppointmentType type;

    @Size(max = 1000, message = "Reason cannot exceed 1000 characters")
    private String reason;
}