package com.smarthospital.doctor.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DoctorCreateRequest {

    @NotBlank(message = "Doctor name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    private String password;

    private String phone;

    @Valid
    @jakarta.validation.constraints.NotNull(
        message = "Doctor professional details are required"
    )
    private DoctorRequest professionalDetails;
}