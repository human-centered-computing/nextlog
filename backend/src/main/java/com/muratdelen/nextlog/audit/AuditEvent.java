package com.muratdelen.nextlog.audit;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.muratdelen.nextlog.common.Severity;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "audit_events")
public class AuditEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Instant eventTime = Instant.now();
    private String module;
    private String environment;
    private String eventType;
    private String action;
    private String actorUserId;
    private String actorUsername;
    private String actorEmail;
    private String targetType;
    private String targetId;
    private String targetName;
    private String ipAddress;
    private String userAgent;
    private String requestId;
    private String correlationId;
    private String sessionId;
    @Enumerated(EnumType.STRING)
    private Severity severity = Severity.INFO;
    private String status;
    @Column(columnDefinition = "TEXT")
    private String message;
    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Instant getEventTime() { return eventTime; }
    public void setEventTime(Instant eventTime) { this.eventTime = eventTime; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public String getEnvironment() { return environment; }
    public void setEnvironment(String environment) { this.environment = environment; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getActorUserId() { return actorUserId; }
    public void setActorUserId(String actorUserId) { this.actorUserId = actorUserId; }
    public String getActorUsername() { return actorUsername; }
    public void setActorUsername(String actorUsername) { this.actorUsername = actorUsername; }
    public String getActorEmail() { return actorEmail; }
    public void setActorEmail(String actorEmail) { this.actorEmail = actorEmail; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public String getTargetId() { return targetId; }
    @JsonAlias("targetUserId")
    public void setTargetId(String targetId) { this.targetId = targetId; }
    public String getTargetName() { return targetName; }
    public void setTargetName(String targetName) { this.targetName = targetName; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getCorrelationId() { return correlationId; }
    @JsonAlias("traceId")
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getMetadataJson() { return metadataJson; }
    @JsonAlias("metadata")
    public void setMetadataJson(String metadataJson) { this.metadataJson = metadataJson; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    @JsonIgnore
    public String getTraceId() { return correlationId; }
    public void setTraceId(String traceId) { this.correlationId = traceId; }
    @JsonIgnore
    public String getTargetUserId() { return targetId; }
    public void setTargetUserId(String targetUserId) { this.targetId = targetUserId; }
    @JsonIgnore
    public String getMetadata() { return metadataJson; }
    public void setMetadata(String metadata) { this.metadataJson = metadata; }
}
