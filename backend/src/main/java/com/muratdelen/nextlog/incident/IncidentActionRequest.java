package com.muratdelen.nextlog.incident;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public record IncidentActionRequest(
        @NotBlank String actionByUserId,
        @NotBlank String actionType,
        String actionByUsername,
        @NotBlank String description,
        Instant actionAt
) {
}
