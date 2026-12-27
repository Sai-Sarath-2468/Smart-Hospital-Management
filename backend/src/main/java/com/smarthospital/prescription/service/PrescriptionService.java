
package com.smarthospital.prescription.service;

import com.smarthospital.appointment.entity.Appointment;
import com.smarthospital.appointment.repository.AppointmentRepository;
import com.smarthospital.common.enums.AppointmentStatus;
import com.smarthospital.doctor.entity.Doctor;
import com.smarthospital.doctor.repository.DoctorRepository;
import com.smarthospital.patient.entity.Patient;
import com.smarthospital.patient.repository.PatientRepository;
import com.smarthospital.prescription.dto.MedicineRequest;
import com.smarthospital.prescription.dto.PrescriptionRequest;
import com.smarthospital.prescription.dto.PrescriptionResponse;
import com.smarthospital.prescription.entity.Prescription;
import com.smarthospital.prescription.entity.PrescriptionMedicine;
import com.smarthospital.prescription.repository.PrescriptionRepository;
import com.smarthospital.user.entity.User;
import com.smarthospital.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    // Create prescription
    public PrescriptionResponse createPrescription(
            String email,
            PrescriptionRequest request) {

        User user = getUser(email);

        if (!user.getRole().name().equals("DOCTOR")) {
            throw new IllegalStateException(
                    "Only doctors can create prescriptions");
        }

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Doctor profile not found"));

        Appointment appointment = appointmentRepository
                .findById(request.getAppointmentId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Appointment not found"));

        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new IllegalStateException(
                    "You can only prescribe for your own appointments");
        }

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Prescription can only be created for completed appointments");
        }

        if (prescriptionRepository.existsByAppointmentId(appointment.getId())) {
            throw new IllegalStateException(
                    "A prescription already exists for this appointment");
        }

        Prescription prescription = Prescription.builder()
                .appointment(appointment)
                .patient(appointment.getPatient())
                .doctor(doctor)
                .diagnosis(request.getDiagnosis())
                .notes(request.getNotes())
                .build();

        for (MedicineRequest medicineRequest : request.getMedicines()) {

            PrescriptionMedicine medicine = PrescriptionMedicine.builder()
                    .prescription(prescription)
                    .medicineName(medicineRequest.getMedicineName())
                    .dosage(medicineRequest.getDosage())
                    .frequency(medicineRequest.getFrequency())
                    .durationDays(medicineRequest.getDurationDays())
                    .instructions(medicineRequest.getInstructions())
                    .build();

            prescription.getMedicines().add(medicine);
        }

        Prescription savedPrescription =
                prescriptionRepository.save(prescription);

        return mapToResponse(savedPrescription);
    }

    // Get prescriptions belonging to logged-in patient
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getMyPrescriptions(String email) {

        User user = getUser(email);

        if (!user.getRole().name().equals("PATIENT")) {
            throw new IllegalStateException(
                    "Only patients can access this endpoint");
        }

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Patient profile not found"));

        return prescriptionRepository
                .findByPatientIdOrderByCreatedAtDesc(patient.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get prescriptions issued by logged-in doctor
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getDoctorPrescriptions(String email) {

        User user = getUser(email);

        if (!user.getRole().name().equals("DOCTOR")) {
            throw new IllegalStateException(
                    "Only doctors can access this endpoint");
        }

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Doctor profile not found"));

        return prescriptionRepository
                .findByDoctorIdOrderByCreatedAtDesc(doctor.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Super Admin: Get all prescriptions
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getAllPrescriptions(String email) {

        User user = getUser(email);

        if (!user.getRole().name().equals("SUPER_ADMIN")) {
            throw new IllegalStateException(
                    "Only Super Admin can access all prescriptions");
        }

        return prescriptionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get prescription by ID with ownership checks
    @Transactional(readOnly = true)
    public PrescriptionResponse getPrescriptionById(
            Long prescriptionId, String email) {

        User user = getUser(email);

        Prescription prescription = prescriptionRepository
                .findById(prescriptionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Prescription not found"));

        String role = user.getRole().name();

        if (role.equals("PATIENT")) {

            if (!prescription.getPatient().getUser().getId()
                    .equals(user.getId())) {
                throw new IllegalStateException(
                        "You cannot access another patient's prescription");
            }

        } else if (role.equals("DOCTOR")) {

            if (!prescription.getDoctor().getUser().getId()
                    .equals(user.getId())) {
                throw new IllegalStateException(
                        "You cannot access another doctor's prescription");
            }

        } else if (!role.equals("SUPER_ADMIN")) {

            throw new IllegalStateException("Access denied");
        }

        return mapToResponse(prescription);
    }

    // Find logged-in user
    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }

    // Convert entity into response DTO
    private PrescriptionResponse mapToResponse(Prescription prescription) {

        return PrescriptionResponse.builder()
                .prescriptionId(prescription.getId())
                .appointmentId(prescription.getAppointment().getId())
                .patientId(prescription.getPatient().getId())
                .patientName(
                        prescription.getPatient().getUser().getFullName())
                .doctorId(prescription.getDoctor().getId())
                .doctorName(
                        prescription.getDoctor().getUser().getFullName())
                .specialization(
                        prescription.getDoctor().getSpecialization())
                .diagnosis(prescription.getDiagnosis())
                .notes(prescription.getNotes())
                .createdAt(prescription.getCreatedAt())
                .medicines(
                        prescription.getMedicines()
                                .stream()
                                .map(this::mapMedicine)
                                .toList()
                )
                .build();
    }

    private PrescriptionResponse.MedicineResponse mapMedicine(
            PrescriptionMedicine medicine) {

        return PrescriptionResponse.MedicineResponse.builder()
                .medicineId(medicine.getId())
                .medicineName(medicine.getMedicineName())
                .dosage(medicine.getDosage())
                .frequency(medicine.getFrequency())
                .durationDays(medicine.getDurationDays())
                .instructions(medicine.getInstructions())
                .build();
    }
}
