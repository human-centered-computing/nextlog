package com.muratdelen.nextlog.incident;

import com.muratdelen.nextlog.common.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.AssertTrue;

import java.time.Instant;

public record IncidentCreateRequest(
        Instant incidentTime,
        @NotBlank String module,
        String environment,
        Severity severity,
        String title,
        @NotBlank String message,
        String exceptionClass,
        String stackTrace,
        String endpoint,
        String httpMethod,
        Integer httpStatus,
        String requestId,
        String correlationId,
        String userId,
        String username,
        String ipAddress,
        String userAgent,
        String metadataJson,
        String traceId,
        String level,
        String exceptionName,
        String requestUrl,
        Integer statusCode,
        String metadata
) {
    @AssertTrue(message = "severity or level is required")
    public boolean isSeverityValid() { return severity != null || text(level); }

    public Severity normalizedSeverity() {
        return severity != null ? severity : Severity.valueOf(level.toUpperCase());
    }
    public String normalizedExceptionClass() { return text(exceptionClass) ? exceptionClass : exceptionName; }
    public String normalizedEndpoint() { return text(endpoint) ? endpoint : requestUrl; }
    public Integer normalizedHttpStatus() { return httpStatus != null ? httpStatus : statusCode; }
    public String normalizedCorrelationId() { return text(correlationId) ? correlationId : traceId; }
    public String normalizedMetadata() { return text(metadataJson) ? metadataJson : metadata; }
    private static boolean text(String value) { return value != null && !value.isBlank(); }
}
