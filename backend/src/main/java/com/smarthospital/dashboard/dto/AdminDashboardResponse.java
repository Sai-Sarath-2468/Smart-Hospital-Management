
package com.smarthospital.dashboard.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AdminDashboardResponse {

    private long totalPatients;

    private long totalDoctors;

    private long totalDepartments;

    private long totalAppointments;

    private long pendingAppointments;

    private long confirmedAppointments;

    private long completedAppointments;

    private long cancelledAppointments;

    private long totalPrescriptions;

    private long totalPayments;

    private long successfulPayments;

    private long pendingPayments;

    private BigDecimal totalRevenue;

    private long pendingLeaveRequests;

    private long approvedLeaveRequests;
}
