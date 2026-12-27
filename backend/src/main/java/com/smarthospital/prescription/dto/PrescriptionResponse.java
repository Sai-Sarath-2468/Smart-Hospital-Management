package com.smarthospital.prescription.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PrescriptionResponse {

    private Long prescriptionId;

    private Long appointmentId;

    private Long patientId;
    private String patientName;

    private Long doctorId;
    private String doctorName;
    private String specialization;

    private String diagnosis;
    private String notes;

    private List<MedicineResponse> medicines;

    private LocalDateTime createdAt;

    @Data
    @Builder
    public static class MedicineResponse {

        private Long medicineId;
        private String medicineName;
        private String dosage;
        private String frequency;
        private Integer durationDays;
        private String instructions;
    }
}