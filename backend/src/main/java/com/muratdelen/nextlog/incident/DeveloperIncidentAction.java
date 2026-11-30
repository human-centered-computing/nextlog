package com.muratdelen.nextlog.incident;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "incident_actions")
public class DeveloperIncidentAction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id", nullable = false)
    private DeveloperIncident incident;
    @Enumerated(EnumType.STRING)
    private IncidentActionType actionType;
    private String actionByUserId;
    private String actionByUsername;
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Long getIncidentId() { return incident == null ? null : incident.getId(); }
    public DeveloperIncident getIncident() { return incident; }
    public void setIncident(DeveloperIncident incident) { this.incident = incident; }
    public IncidentActionType getActionType() { return actionType; }
    public void setActionType(IncidentActionType actionType) { this.actionType = actionType; }
    public void setActionType(String value) { this.actionType = IncidentActionType.valueOf(value.toUpperCase()); }
    public String getActionByUserId() { return actionByUserId; }
    public void setActionByUserId(String actionByUserId) { this.actionByUserId = actionByUserId; }
    public String getActionByUsername() { return actionByUsername; }
    public void setActionByUsername(String actionByUsername) { this.actionByUsername = actionByUsername; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getActionAt() { return createdAt; }
    public void setActionAt(Instant value) { createdAt = value; }
}
