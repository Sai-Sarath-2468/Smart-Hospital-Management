package com.smarthospital.appointment.dto;

import com.smarthospital.common.enums.AppointmentStatus;
import com.smarthospital.common.enums.AppointmentType;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AppointmentResponse {

    private Long appointmentId;

    private Long patientId;
    private String patientName;

    private Long doctorId;
    private String doctorName;
    private String specialization;

    private LocalDateTime appointmentDateTime;

    private AppointmentStatus status;
    private AppointmentType type;

    private String reason;
    private String cancellationReason;

    private LocalDateTime createdAt;
}