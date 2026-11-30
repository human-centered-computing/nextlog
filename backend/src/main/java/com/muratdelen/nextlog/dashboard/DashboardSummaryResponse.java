package com.muratdelen.nextlog.dashboard;

public record DashboardSummaryResponse(
        long todayEventCount,
        long totalAuditEvents,
        long openIncidentCount,
        long criticalIncidentCount,
        long failedLoginCount,
        long resolvedIncidentCount,
        long totalApplicationLogs
) {
}
