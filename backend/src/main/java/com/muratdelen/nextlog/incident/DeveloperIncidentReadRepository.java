package com.muratdelen.nextlog.incident;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeveloperIncidentReadRepository extends JpaRepository<DeveloperIncidentRead, Long> {
    List<DeveloperIncidentRead> findByIncidentIdOrderByReadAtAsc(Long incidentId);
}
