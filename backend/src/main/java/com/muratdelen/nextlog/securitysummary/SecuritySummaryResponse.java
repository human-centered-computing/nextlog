package com.muratdelen.nextlog.securitysummary;

import com.muratdelen.nextlog.audit.AuditEvent;

import java.util.List;

public record SecuritySummaryResponse(
        List<SecurityCountResponse> failedLoginsByUser,
        List<SecurityCountResponse> failedLoginsByIpAddress,
        List<AuditEvent> recentSuccessfulLogins,
        List<AuditEvent> recentFailedLogins,
        List<AuditEvent> recentAdminActions
) {
}
