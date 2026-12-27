
package com.smarthospital.dashboard.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DoctorDashboardResponse {

    private long totalAppointments;

    private long todayAppointments;

    private long pendingAppointments;

    private long confirmedAppointments;

    private long completedAppointments;

    private long cancelledAppointments;

    private long totalPatients;
}
