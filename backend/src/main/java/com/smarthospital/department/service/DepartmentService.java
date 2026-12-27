package com.smarthospital.department.service;

import com.smarthospital.department.dto.DepartmentRequest;
import com.smarthospital.department.dto.DepartmentResponse;
import com.smarthospital.department.entity.Department;
import com.smarthospital.department.repository.DepartmentRepository;
import com.smarthospital.exception.DuplicateResourceException;
import com.smarthospital.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    // Create a new department
    @Transactional
    public DepartmentResponse createDepartment(
            DepartmentRequest request
    ) {

        String name = request.getName().trim();

        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException(
                    "Department already exists"
            );
        }

        Department department = Department.builder()
                .name(name)
                .description(request.getDescription())
                .active(true)
                .build();

        Department savedDepartment =
                departmentRepository.save(department);

        return mapToResponse(savedDepartment);
    }

    // Retrieve all active departments
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {

        return departmentRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Retrieve department by ID
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long departmentId) {

        Department department = departmentRepository
                .findById(departmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with ID: "
                                        + departmentId
                        )
                );

        return mapToResponse(department);
    }

    // Update department details
    @Transactional
    public DepartmentResponse updateDepartment(
            Long departmentId,
            DepartmentRequest request
    ) {

        Department department = departmentRepository
                .findById(departmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with ID: "
                                        + departmentId
                        )
                );

        String newName = request.getName().trim();

        if (!department.getName().equalsIgnoreCase(newName)
                && departmentRepository.existsByNameIgnoreCase(newName)) {

            throw new DuplicateResourceException(
                    "Department name already exists"
            );
        }

        department.setName(newName);
        department.setDescription(request.getDescription());

        Department updatedDepartment =
                departmentRepository.save(department);

        return mapToResponse(updatedDepartment);
    }

    // Activate or deactivate a department
    @Transactional
    public DepartmentResponse updateDepartmentStatus(
            Long departmentId,
            boolean active
    ) {

        Department department = departmentRepository
                .findById(departmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with ID: "
                                        + departmentId
                        )
                );

        department.setActive(active);

        Department updatedDepartment =
                departmentRepository.save(department);

        return mapToResponse(updatedDepartment);
    }

    // Convert entity to response DTO
    private DepartmentResponse mapToResponse(
            Department department
    ) {

        return DepartmentResponse.builder()
                .departmentId(department.getId())
                .name(department.getName())
                .description(department.getDescription())
                .active(department.isActive())
                .createdAt(department.getCreatedAt())
                .updatedAt(department.getUpdatedAt())
                .build();
    }
}