package com.muratdelen.nextlog.incident;

public class IncidentNotFoundException extends RuntimeException {
    public IncidentNotFoundException(Long id) {
        super("Developer incident not found: " + id);
    }
}
