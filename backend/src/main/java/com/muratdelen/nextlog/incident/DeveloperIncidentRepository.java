package com.muratdelen.nextlog.incident;

import com.muratdelen.nextlog.common.Severity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

import java.time.Instant;
import java.util.List;

public interface DeveloperIncidentRepository extends JpaRepository<DeveloperIncident, Long>,
        JpaSpecificationExecutor<DeveloperIncident> {
    long countByIncidentTimeGreaterThanEqual(Instant since);
    long countByStatus(IncidentStatus status);
    long countBySeverity(Severity severity);

    @Query("""
            select i.module as value, count(i) as count
            from DeveloperIncident i
            group by i.module
            order by count(i) desc
            """)
    List<com.muratdelen.nextlog.audit.AuditEventCountView> findCountsByModule();

    @Query(value = """
            select to_char(date_trunc('day', incident_time), 'YYYY-MM-DD') as value, count(*) as count
            from developer_incidents
            where incident_time >= :since and level in ('ERROR', 'CRITICAL')
            group by date_trunc('day', incident_time)
            order by date_trunc('day', incident_time)
            """, nativeQuery = true)
    List<com.muratdelen.nextlog.audit.AuditEventCountView> findErrorTrend(Instant since);

    List<DeveloperIncident> findAllByOrderByIncidentTimeDesc(Pageable pageable);
}
