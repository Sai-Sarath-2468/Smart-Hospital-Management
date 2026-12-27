package com.smarthospital.prescription.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PrescriptionRequest {

    @NotNull(message = "Appointment ID is required")
    private Long appointmentId;

    @Size(max = 2000, message = "Diagnosis cannot exceed 2000 characters")
    private String diagnosis;

    @Size(max = 2000, message = "Notes cannot exceed 2000 characters")
    private String notes;

    @NotEmpty(message = "At least one medicine is required")
    @Valid
    private List<MedicineRequest> medicines;
}