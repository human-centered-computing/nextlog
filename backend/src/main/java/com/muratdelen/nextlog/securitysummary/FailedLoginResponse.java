package com.muratdelen.nextlog.securitysummary;

import com.muratdelen.nextlog.audit.AuditEvent;

import java.util.List;

public record FailedLoginResponse(
        List<SecurityCountResponse> byUser,
        List<SecurityCountResponse> byIpAddress,
        List<AuditEvent> recent
) {
}
