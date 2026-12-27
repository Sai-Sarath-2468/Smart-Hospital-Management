package com.smarthospital.patient.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class PatientResponse {

    private Long patientId;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;

    private LocalDate dateOfBirth;
    private String gender;
    private String bloodGroup;
    private String address;

    private String emergencyContactName;
    private String emergencyContactPhone;

    private LocalDateTime createdAt;
}