package com.muratdelen.nextlog.incident;

import jakarta.validation.constraints.NotBlank;

public record IncidentTransitionRequest(
        @NotBlank String actionByUserId,
        String actionByUsername,
        @NotBlank String description
) {
}
