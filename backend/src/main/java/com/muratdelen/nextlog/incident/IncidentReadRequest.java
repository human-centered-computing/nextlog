package com.muratdelen.nextlog.incident;

import jakarta.validation.constraints.NotBlank;

public record IncidentReadRequest(@NotBlank String readByUserId, String readByUsername) {
}
