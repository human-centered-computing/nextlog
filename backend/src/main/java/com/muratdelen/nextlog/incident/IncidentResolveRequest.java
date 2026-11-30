package com.muratdelen.nextlog.incident;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public record IncidentResolveRequest(
        @NotBlank String resolvedByUserId,
        String resolvedByUsername,
        @NotBlank String resolutionDescription,
        Instant resolvedAt
) {
}
