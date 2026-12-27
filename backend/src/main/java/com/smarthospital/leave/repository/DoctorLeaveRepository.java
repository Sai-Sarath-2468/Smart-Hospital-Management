
package com.smarthospital.leave.repository;

import com.smarthospital.common.enums.LeaveStatus;
import com.smarthospital.leave.entity.DoctorLeave;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DoctorLeaveRepository
        extends JpaRepository<DoctorLeave, Long> {

    // Get leave requests belonging to a doctor
    List<DoctorLeave> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);

    // Get all leave requests
    List<DoctorLeave> findAllByOrderByCreatedAtDesc();

    // Check overlapping leave requests for a doctor
    boolean existsByDoctorIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long doctorId,
            LeaveStatus status,
            LocalDate endDate,
            LocalDate startDate
    );

    // Check overlapping leaves with multiple statuses
    boolean existsByDoctorIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long doctorId,
            List<LeaveStatus> statuses,
            LocalDate endDate,
            LocalDate startDate
    );
}
