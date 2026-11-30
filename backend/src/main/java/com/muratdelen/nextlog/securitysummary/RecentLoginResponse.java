package com.muratdelen.nextlog.securitysummary;

import com.muratdelen.nextlog.audit.AuditEvent;

import java.util.List;

public record RecentLoginResponse(
        List<AuditEvent> successful,
        List<AuditEvent> failed
) {
}
