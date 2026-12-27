package com.smarthospital.doctor.service;

import com.smarthospital.common.enums.Role;
import com.smarthospital.doctor.dto.DoctorCreateRequest;
import com.smarthospital.doctor.dto.DoctorRequest;
import com.smarthospital.doctor.dto.DoctorResponse;
import com.smarthospital.doctor.entity.Doctor;
import com.smarthospital.doctor.repository.DoctorRepository;
import com.smarthospital.exception.DuplicateResourceException;
import com.smarthospital.exception.ResourceNotFoundException;
import com.smarthospital.user.entity.User;
import com.smarthospital.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Create a doctor account and professional profile
    @Transactional
    public DoctorResponse createDoctor(DoctorCreateRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "Email is already registered"
            );
        }

        String licenseNumber =
                request.getProfessionalDetails()
                        .getLicenseNumber().trim();

        if (doctorRepository.existsByLicenseNumber(licenseNumber)) {
            throw new DuplicateResourceException(
                    "Doctor license number already exists"
            );
        }

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(Role.DOCTOR)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);

        Doctor doctor = Doctor.builder()
                .user(savedUser)
                .specialization(
                        request.getProfessionalDetails()
                                .getSpecialization().trim()
                )
                .qualification(
                        request.getProfessionalDetails()
                                .getQualification().trim()
                )
                .experienceYears(
                        request.getProfessionalDetails()
                                .getExperienceYears()
                )
                .consultationFee(
                        request.getProfessionalDetails()
                                .getConsultationFee()
                )
                .licenseNumber(licenseNumber)
                .bio(request.getProfessionalDetails().getBio())
                .available(true)
                .build();

        Doctor savedDoctor = doctorRepository.save(doctor);

        return mapToResponse(savedDoctor);
    }

    // Retrieve all available doctors
    @Transactional(readOnly = true)
    public List<DoctorResponse> getAllDoctors() {

        return doctorRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Retrieve one doctor using doctor ID
    @Transactional(readOnly = true)
    public DoctorResponse getDoctorById(Long doctorId) {

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor not found with ID: " + doctorId
                        )
                );

        return mapToResponse(doctor);
    }

    // Update professional information
    @Transactional
    public DoctorResponse updateDoctor(
            Long doctorId,
            DoctorRequest request
    ) {

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor not found with ID: " + doctorId
                        )
                );

        String licenseNumber = request.getLicenseNumber().trim();

        if (!doctor.getLicenseNumber().equals(licenseNumber)
                && doctorRepository.existsByLicenseNumber(licenseNumber)) {

            throw new DuplicateResourceException(
                    "Doctor license number already exists"
            );
        }

        doctor.setSpecialization(request.getSpecialization().trim());
        doctor.setQualification(request.getQualification().trim());
        doctor.setExperienceYears(request.getExperienceYears());
        doctor.setConsultationFee(request.getConsultationFee());
        doctor.setLicenseNumber(licenseNumber);
        doctor.setBio(request.getBio());

        Doctor updatedDoctor = doctorRepository.save(doctor);

        return mapToResponse(updatedDoctor);
    }

    // Retrieve the logged-in doctor's own profile
    @Transactional(readOnly = true)
    public DoctorResponse getMyProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor profile not found"
                        )
                );

        return mapToResponse(doctor);
    }

    // Convert Doctor entity into response DTO
    private DoctorResponse mapToResponse(Doctor doctor) {

        User user = doctor.getUser();

        return DoctorResponse.builder()
                .doctorId(doctor.getId())
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .specialization(doctor.getSpecialization())
                .qualification(doctor.getQualification())
                .experienceYears(doctor.getExperienceYears())
                .consultationFee(doctor.getConsultationFee())
                .licenseNumber(doctor.getLicenseNumber())
                .bio(doctor.getBio())
                .available(doctor.isAvailable())
                .createdAt(doctor.getCreatedAt())
                .build();
    }
}