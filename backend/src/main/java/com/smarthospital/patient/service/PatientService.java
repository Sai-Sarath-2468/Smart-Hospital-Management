package com.smarthospital.patient.service;

import com.smarthospital.exception.DuplicateResourceException;
import com.smarthospital.exception.ResourceNotFoundException;
import com.smarthospital.patient.dto.PatientProfileRequest;
import com.smarthospital.patient.dto.PatientResponse;
import com.smarthospital.patient.entity.Patient;
import com.smarthospital.patient.repository.PatientRepository;
import com.smarthospital.user.entity.User;
import com.smarthospital.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    @Transactional
    public PatientResponse createProfile(
            String email,
            PatientProfileRequest request
    ) {

        User user = getUserByEmail(email);

        if (!"PATIENT".equals(user.getRole().name())) {
            throw new AccessDeniedException(
                    "Only patients can create patient profiles"
            );
        }

        if (patientRepository.existsByUserId(user.getId())) {
            throw new DuplicateResourceException(
                    "Patient profile already exists"
            );
        }

        Patient patient = Patient.builder()
                .user(user)
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .bloodGroup(request.getBloodGroup())
                .address(request.getAddress())
                .emergencyContactName(request.getEmergencyContactName())
                .emergencyContactPhone(request.getEmergencyContactPhone())
                .build();

        Patient savedPatient = patientRepository.save(patient);

        return mapToResponse(savedPatient);
    }

    @Transactional(readOnly = true)
    public PatientResponse getMyProfile(String email) {

        User user = getUserByEmail(email);

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Patient profile not found"
                        )
                );

        return mapToResponse(patient);
    }

    @Transactional
    public PatientResponse updateMyProfile(
            String email,
            PatientProfileRequest request
    ) {

        User user = getUserByEmail(email);

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Patient profile not found"
                        )
                );

        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setAddress(request.getAddress());
        patient.setEmergencyContactName(request.getEmergencyContactName());
        patient.setEmergencyContactPhone(request.getEmergencyContactPhone());

        Patient updatedPatient = patientRepository.save(patient);

        return mapToResponse(updatedPatient);
    }

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );
    }

    private PatientResponse mapToResponse(Patient patient) {

        User user = patient.getUser();

        return PatientResponse.builder()
                .patientId(patient.getId())
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .dateOfBirth(patient.getDateOfBirth())
                .gender(patient.getGender())
                .bloodGroup(patient.getBloodGroup())
                .address(patient.getAddress())
                .emergencyContactName(patient.getEmergencyContactName())
                .emergencyContactPhone(patient.getEmergencyContactPhone())
                .createdAt(patient.getCreatedAt())
                .build();
    }
}