
package com.smarthospital.dashboard.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PatientDashboardResponse {

    private long totalAppointments;

    private long upcomingAppointments;

    private long completedAppointments;

    private long cancelledAppointments;

    private long totalPrescriptions;

    private long totalPayments;

    private long successfulPayments;

    private long pendingPayments;

    private BigDecimal totalAmountPaid;
}
