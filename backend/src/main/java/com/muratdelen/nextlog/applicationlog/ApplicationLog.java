package com.muratdelen.nextlog.applicationlog;

import com.muratdelen.nextlog.common.Severity;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "application_logs")
public class ApplicationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Instant logTime = Instant.now();
    private String module;
    private String environment;
    @Enumerated(EnumType.STRING)
    private Severity level = Severity.INFO;
    private String logger;
    @Column(columnDefinition = "TEXT")
    private String message;
    private String exceptionClass;
    @Column(columnDefinition = "TEXT")
    private String stackTrace;
    private String requestId;
    private String correlationId;
    private String userId;
    private String username;
    private String ipAddress;
    @Column(columnDefinition = "TEXT")
    private String metadataJson;
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Instant getLogTime() { return logTime; }
    public void setLogTime(Instant logTime) { this.logTime = logTime; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public String getEnvironment() { return environment; }
    public void setEnvironment(String environment) { this.environment = environment; }
    public Severity getLevel() { return level; }
    public void setLevel(Severity level) { this.level = level; }
    public String getLogger() { return logger; }
    public void setLogger(String logger) { this.logger = logger; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getExceptionClass() { return exceptionClass; }
    public void setExceptionClass(String exceptionClass) { this.exceptionClass = exceptionClass; }
    public String getStackTrace() { return stackTrace; }
    public void setStackTrace(String stackTrace) { this.stackTrace = stackTrace; }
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
    public String getMetadataJson() { return metadataJson; }
    public void setMetadataJson(String metadataJson) { this.metadataJson = metadataJson; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
