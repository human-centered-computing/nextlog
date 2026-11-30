package com.muratdelen.nextlog.incident;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.muratdelen.nextlog.common.Severity;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "developer_incidents")
public class DeveloperIncident {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Instant incidentTime = Instant.now();
    private String module;
    private String environment;
    @Enumerated(EnumType.STRING)
    @Column(name = "level")
    private Severity severity = Severity.ERROR;
    @Enumerated(EnumType.STRING)
    @Column(name = "incident_status")
    private IncidentStatus status = IncidentStatus.OPEN;
    private String title;
    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;
    @Column(name = "exception_name")
    private String exceptionClass;
    @Column(columnDefinition = "TEXT")
    private String stackTrace;
    @Column(name = "request_url", columnDefinition = "TEXT")
    private String endpoint;
    private String httpMethod;
    @Column(name = "status_code")
    private Integer httpStatus;
    private String requestId;
    private String correlationId;
    private String userId;
    private String username;
    private String ipAddress;
    private String userAgent;
    private String firstReadByUserId;
    private String firstReadByUsername;
    private Instant firstReadAt;
    private String resolvedByUserId;
    private String resolvedByUsername;
    private Instant resolvedAt;
    @Column(name = "resolution_description", columnDefinition = "TEXT")
    private String resolutionNote;
    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadataJson;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    @PreUpdate
    void updateTimestamp() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public Instant getIncidentTime() { return incidentTime; }
    public void setIncidentTime(Instant incidentTime) { this.incidentTime = incidentTime; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public String getEnvironment() { return environment; }
    public void setEnvironment(String environment) { this.environment = environment; }
    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }
    public IncidentStatus getStatus() { return status; }
    public void setStatus(IncidentStatus status) { this.status = status; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getExceptionClass() { return exceptionClass; }
    public void setExceptionClass(String exceptionClass) { this.exceptionClass = exceptionClass; }
    public String getStackTrace() { return stackTrace; }
    public void setStackTrace(String stackTrace) { this.stackTrace = stackTrace; }
    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String endpoint) { this.endpoint = endpoint; }
    public String getHttpMethod() { return httpMethod; }
    public void setHttpMethod(String httpMethod) { this.httpMethod = httpMethod; }
    public Integer getHttpStatus() { return httpStatus; }
    public void setHttpStatus(Integer httpStatus) { this.httpStatus = httpStatus; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public String getFirstReadByUserId() { return firstReadByUserId; }
    public void setFirstReadByUserId(String firstReadByUserId) { this.firstReadByUserId = firstReadByUserId; }
    public String getFirstReadByUsername() { return firstReadByUsername; }
    public void setFirstReadByUsername(String firstReadByUsername) { this.firstReadByUsername = firstReadByUsername; }
    public Instant getFirstReadAt() { return firstReadAt; }
    public void setFirstReadAt(Instant firstReadAt) { this.firstReadAt = firstReadAt; }
    public String getResolvedByUserId() { return resolvedByUserId; }
    public void setResolvedByUserId(String resolvedByUserId) { this.resolvedByUserId = resolvedByUserId; }
    public String getResolvedByUsername() { return resolvedByUsername; }
    public void setResolvedByUsername(String resolvedByUsername) { this.resolvedByUsername = resolvedByUsername; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; }
    public String getMetadataJson() { return metadataJson; }
    public void setMetadataJson(String metadataJson) { this.metadataJson = metadataJson; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    @JsonIgnore
    public String getTraceId() { return correlationId; }
    public void setTraceId(String traceId) { this.correlationId = traceId; }
    @JsonIgnore
    public String getLevel() { return severity == null ? null : severity.name(); }
    public void setLevel(String level) { if (level != null) this.severity = Severity.valueOf(level.toUpperCase()); }
    @JsonIgnore
    public String getExceptionName() { return exceptionClass; }
    public void setExceptionName(String value) { exceptionClass = value; }
    @JsonIgnore
    public String getRequestUrl() { return endpoint; }
    public void setRequestUrl(String value) { endpoint = value; }
    @JsonIgnore
    public Integer getStatusCode() { return httpStatus; }
    public void setStatusCode(Integer value) { httpStatus = value; }
    @JsonIgnore
    public IncidentStatus getIncidentStatus() { return status; }
    public void setIncidentStatus(IncidentStatus value) { status = value; }
    @JsonIgnore
    public String getResolutionDescription() { return resolutionNote; }
    public void setResolutionDescription(String value) { resolutionNote = value; }
    @JsonIgnore
    public String getMetadata() { return metadataJson; }
    public void setMetadata(String value) { metadataJson = value; }
}
