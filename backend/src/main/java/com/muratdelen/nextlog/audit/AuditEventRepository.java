package com.muratdelen.nextlog.audit;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long>, JpaSpecificationExecutor<AuditEvent> {

    long countByCreatedAtGreaterThanEqual(Instant since);

    @Query("""
            select count(a)
            from AuditEvent a
            where lower(a.action) in ('login_error', 'login_failed')
               or (lower(a.action) like '%login%' and lower(a.status) = 'failed')
            """)
    long countFailedLogins();

    @Query("""
            select a.actorUserId as value, count(a) as count
            from AuditEvent a
            where a.actorUserId is not null
              and a.actorUserId <> ''
              and (
                    lower(a.action) in ('login_error', 'login_failed')
                    or (lower(a.action) like '%login%' and lower(a.status) = 'failed')
                  )
            group by a.actorUserId
            order by count(a) desc
            """)
    List<AuditEventCountView> findFailedLoginCountsByActorUserId(Pageable pageable);

    @Query("""
            select a.ipAddress as value, count(a) as count
            from AuditEvent a
            where a.ipAddress is not null
              and a.ipAddress <> ''
              and (
                    lower(a.action) in ('login_error', 'login_failed')
                    or (lower(a.action) like '%login%' and lower(a.status) = 'failed')
                  )
            group by a.ipAddress
            order by count(a) desc
            """)
    List<AuditEventCountView> findFailedLoginCountsByIpAddress(Pageable pageable);

    @Query("""
            select a
            from AuditEvent a
            where lower(a.action) in ('login', 'login_success')
               or (lower(a.action) like '%login%' and lower(a.status) = 'success')
            order by a.createdAt desc
            """)
    List<AuditEvent> findRecentSuccessfulLogins(Pageable pageable);

    @Query("""
            select a
            from AuditEvent a
            where lower(a.action) in ('login_error', 'login_failed')
               or (lower(a.action) like '%login%' and lower(a.status) = 'failed')
            order by a.createdAt desc
            """)
    List<AuditEvent> findRecentFailedLogins(Pageable pageable);

    @Query("""
            select a
            from AuditEvent a
            where lower(a.action) like 'admin_%'
               or lower(a.action) = 'admin_action'
               or lower(a.action) in (
                    'user_created', 'user_updated', 'user_disabled', 'user_enabled', 'user_deleted',
                    'role_assigned', 'role_removed', 'group_assigned', 'group_removed'
               )
            order by a.createdAt desc
            """)
    List<AuditEvent> findRecentAdminActions(Pageable pageable);

    @Query("""
            select a from AuditEvent a
            where lower(a.action) like 'mfa_%'
            order by a.eventTime desc
            """)
    List<AuditEvent> findRecentMfaEvents(Pageable pageable);

    List<AuditEvent> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("""
            select a.module as value, count(a) as count
            from AuditEvent a
            group by a.module
            order by count(a) desc
            """)
    List<AuditEventCountView> findCountsByModule();

    @Query(value = """
            select to_char(date_trunc('day', created_at), 'YYYY-MM-DD') as value, count(*) as count
            from audit_events
            where created_at >= :since
            group by date_trunc('day', created_at)
            order by date_trunc('day', created_at)
            """, nativeQuery = true)
    List<AuditEventCountView> findDailyCounts(Instant since);

    @Query("""
            select a.ipAddress as value, count(a) as count
            from AuditEvent a
            where a.ipAddress is not null
              and a.ipAddress <> ''
              and (
                    lower(a.action) in ('login_error', 'login_failed')
                    or (lower(a.action) like '%login%' and lower(a.status) = 'failed')
                  )
            group by a.ipAddress
            having count(a) >= :threshold
            order by count(a) desc
            """)
    List<AuditEventCountView> findSuspiciousIpAddresses(long threshold, Pageable pageable);
}
