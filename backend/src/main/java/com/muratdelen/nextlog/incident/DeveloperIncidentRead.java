package com.muratdelen.nextlog.incident;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "developer_incident_reads")
public class DeveloperIncidentRead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id", nullable = false)
    private DeveloperIncident incident;

    private String readByUserId;
    private Instant readAt = Instant.now();

    public Long getId() { return id; }

    @JsonIgnore
    public DeveloperIncident getIncident() { return incident; }

    public void setIncident(DeveloperIncident incident) { this.incident = incident; }
    public String getReadByUserId() { return readByUserId; }
    public void setReadByUserId(String readByUserId) { this.readByUserId = readByUserId; }
    public Instant getReadAt() { return readAt; }
    public void setReadAt(Instant readAt) { this.readAt = readAt; }
}
