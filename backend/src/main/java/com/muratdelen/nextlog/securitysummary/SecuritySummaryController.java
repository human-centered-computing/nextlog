package com.muratdelen.nextlog.securitysummary;

import com.muratdelen.nextlog.audit.AuditEventCountView;
import com.muratdelen.nextlog.audit.AuditEventRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/security")
public class SecuritySummaryController {

    private final AuditEventRepository auditEventRepository;

    public SecuritySummaryController(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    @GetMapping("/summary")
    public SecuritySummaryResponse summary(@RequestParam(defaultValue = "10") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        PageRequest pageRequest = PageRequest.of(0, safeLimit);

        return new SecuritySummaryResponse(
                toCountResponses(auditEventRepository.findFailedLoginCountsByActorUserId(pageRequest)),
                toCountResponses(auditEventRepository.findFailedLoginCountsByIpAddress(pageRequest)),
                auditEventRepository.findRecentSuccessfulLogins(pageRequest),
                auditEventRepository.findRecentFailedLogins(pageRequest),
                auditEventRepository.findRecentAdminActions(pageRequest)
        );
    }

    @GetMapping("/failed-logins")
    public FailedLoginResponse failedLogins(@RequestParam(defaultValue = "10") int limit) {
        PageRequest pageRequest = pageRequest(limit);
        return new FailedLoginResponse(
                toCountResponses(auditEventRepository.findFailedLoginCountsByActorUserId(pageRequest)),
                toCountResponses(auditEventRepository.findFailedLoginCountsByIpAddress(pageRequest)),
                auditEventRepository.findRecentFailedLogins(pageRequest)
        );
    }

    @GetMapping("/admin-actions")
    public List<com.muratdelen.nextlog.audit.AuditEvent> adminActions(
            @RequestParam(defaultValue = "20") int limit) {
        return auditEventRepository.findRecentAdminActions(pageRequest(limit));
    }

    @GetMapping("/suspicious-ips")
    public List<SecurityCountResponse> suspiciousIps(@RequestParam(defaultValue = "20") int limit) {
        return toCountResponses(auditEventRepository.findSuspiciousIpAddresses(5, pageRequest(limit)));
    }

    @GetMapping("/recent-logins")
    public RecentLoginResponse recentLogins(@RequestParam(defaultValue = "20") int limit) {
        PageRequest pageRequest = pageRequest(limit);
        return new RecentLoginResponse(
                auditEventRepository.findRecentSuccessfulLogins(pageRequest),
                auditEventRepository.findRecentFailedLogins(pageRequest)
        );
    }

    @GetMapping("/mfa-events")
    public List<com.muratdelen.nextlog.audit.AuditEvent> mfaEvents(
            @RequestParam(defaultValue = "20") int limit) {
        return auditEventRepository.findRecentMfaEvents(pageRequest(limit));
    }

    private PageRequest pageRequest(int limit) {
        return PageRequest.of(0, Math.max(1, Math.min(limit, 100)));
    }

    private List<SecurityCountResponse> toCountResponses(List<AuditEventCountView> values) {
        return values.stream()
                .map(value -> new SecurityCountResponse(value.getValue(), value.getCount()))
                .toList();
    }
}
