package com.muratdelen.nextlog.dashboard;

import com.muratdelen.nextlog.applicationlog.ApplicationLogRepository;
import com.muratdelen.nextlog.audit.*;
import com.muratdelen.nextlog.common.Severity;
import com.muratdelen.nextlog.incident.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final AuditEventRepository audits;
    private final DeveloperIncidentRepository incidents;
    private final ApplicationLogRepository logs;
    private final IdentitySessionService identitySessions;

    public DashboardController(AuditEventRepository audits, DeveloperIncidentRepository incidents,
                               ApplicationLogRepository logs, IdentitySessionService identitySessions) {
        this.audits = audits;
        this.incidents = incidents;
        this.logs = logs;
        this.identitySessions = identitySessions;
    }

    @GetMapping("/summary")
    public DashboardSummaryResponse summary() {
        Instant today = LocalDate.now(ZoneOffset.UTC).atStartOfDay().toInstant(ZoneOffset.UTC);
        long open = Stream.of(IncidentStatus.OPEN, IncidentStatus.READ, IncidentStatus.IN_PROGRESS,
                        IncidentStatus.FIXED, IncidentStatus.REOPENED)
                .mapToLong(incidents::countByStatus).sum();
        return new DashboardSummaryResponse(
                audits.countByCreatedAtGreaterThanEqual(today) + incidents.countByIncidentTimeGreaterThanEqual(today),
                audits.count(), open, incidents.countBySeverity(Severity.CRITICAL), audits.countFailedLogins(),
                incidents.countByStatus(IncidentStatus.RESOLVED), logs.count()
        );
    }

    @GetMapping("/recent-events")
    public List<Object> recentEvents(@RequestParam(defaultValue = "20") int limit) {
        int safe = Math.max(1, Math.min(limit, 100));
        List<Object> result = new ArrayList<>();
        result.addAll(audits.findAllByOrderByCreatedAtDesc(PageRequest.of(0, safe)));
        result.addAll(incidents.findAllByOrderByIncidentTimeDesc(PageRequest.of(0, safe)));
        result.sort(Comparator.comparing(this::eventTime).reversed());
        return result.stream().limit(safe).toList();
    }

    @GetMapping("/module-summary")
    public List<DashboardCountResponse> moduleSummary() {
        Map<String, Long> totals = new HashMap<>();
        audits.findCountsByModule().forEach(v -> totals.merge(v.getValue(), v.getCount(), Long::sum));
        incidents.findCountsByModule().forEach(v -> totals.merge(v.getValue(), v.getCount(), Long::sum));
        return totals.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> new DashboardCountResponse(e.getKey(), e.getValue())).toList();
    }

    @GetMapping("/daily-counts")
    public List<DashboardCountResponse> dailyCounts(@RequestParam(defaultValue = "30") int days) {
        int safe = Math.max(1, Math.min(days, 366));
        return audits.findDailyCounts(Instant.now().minus(safe - 1L, ChronoUnit.DAYS)).stream()
                .map(v -> new DashboardCountResponse(v.getValue(), v.getCount())).toList();
    }

    @GetMapping("/error-trend")
    public List<DashboardCountResponse> errorTrend(@RequestParam(defaultValue = "30") int days) {
        int safe = Math.max(1, Math.min(days, 366));
        return incidents.findErrorTrend(Instant.now().minus(safe - 1L, ChronoUnit.DAYS)).stream()
                .map(v -> new DashboardCountResponse(v.getValue(), v.getCount())).toList();
    }

    @GetMapping("/online-users")
    public OnlineUsersResponse onlineUsers() {
        return identitySessions.onlineUsers();
    }

    private Instant eventTime(Object value) {
        if (value instanceof AuditEvent audit) return audit.getEventTime();
        if (value instanceof DeveloperIncident incident) return incident.getIncidentTime();
        return Instant.EPOCH;
    }
}
