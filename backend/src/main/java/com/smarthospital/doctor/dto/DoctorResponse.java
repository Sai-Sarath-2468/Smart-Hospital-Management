package com.smarthospital.doctor.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class DoctorResponse {

    private Long doctorId;
    private Long userId;

    private String fullName;
    private String email;
    private String phone;

    private String specialization;
    private String qualification;
    private Integer experienceYears;
    private BigDecimal consultationFee;

    private String licenseNumber;
    private String bio;
    private boolean available;

    private LocalDateTime createdAt;
}