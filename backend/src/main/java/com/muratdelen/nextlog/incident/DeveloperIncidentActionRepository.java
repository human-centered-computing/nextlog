package com.muratdelen.nextlog.incident;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DeveloperIncidentActionRepository extends JpaRepository<DeveloperIncidentAction, Long> {
    @Query("select a from DeveloperIncidentAction a where a.incident.id = :incidentId order by a.createdAt")
    List<DeveloperIncidentAction> findForIncident(@Param("incidentId") Long incidentId);
}
