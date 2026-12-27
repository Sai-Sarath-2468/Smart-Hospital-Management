package com.smarthospital.appointment.repository;

import com.smarthospital.appointment.entity.Appointment;
import com.smarthospital.common.enums.AppointmentStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientIdOrderByAppointmentDateTimeDesc(
            Long patientId
    );

    List<Appointment> findByDoctorIdOrderByAppointmentDateTimeAsc(
            Long doctorId
    );

    List<Appointment> findByStatus(AppointmentStatus status);

    boolean existsByDoctorIdAndAppointmentDateTimeAndStatusIn(
            Long doctorId,
            LocalDateTime appointmentDateTime,
            List<AppointmentStatus> statuses
    );
}