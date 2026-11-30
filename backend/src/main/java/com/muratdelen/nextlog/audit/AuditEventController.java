package com.muratdelen.nextlog.audit;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muratdelen.nextlog.common.SensitiveDataMasker;
import com.muratdelen.nextlog.common.Severity;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/audit-events")
public class AuditEventController {
    private final AuditEventRepository repository;
    private final AuditEventActionNormalizer actionNormalizer;
    private final SensitiveDataMasker masker;
    private final ObjectMapper objectMapper;

    public AuditEventController(AuditEventRepository repository,
                                AuditEventActionNormalizer actionNormalizer,
                                SensitiveDataMasker masker,
                                ObjectMapper objectMapper) {
        this.repository = repository;
        this.actionNormalizer = actionNormalizer;
        this.masker = masker;
        this.objectMapper = objectMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuditEvent create(@Valid @RequestBody AuditEvent event) {
        event.setAction(actionNormalizer.normalize(event.getAction(), event.getStatus()));
        hydrateFromMetadata(event);
        if (event.getEventTime() == null) event.setEventTime(Instant.now());
        if (event.getSeverity() == null) event.setSeverity(Severity.INFO);
        event.setMessage(masker.mask(event.getMessage()));
        event.setMetadataJson(masker.mask(event.getMetadataJson()));
        event.setActorEmail(masker.mask(event.getActorEmail()));
        return repository.save(event);
    }

    private void hydrateFromMetadata(AuditEvent event) {
        if (event.getMetadataJson() == null || event.getMetadataJson().isBlank()) return;
        try {
            JsonNode metadata = objectMapper.readTree(event.getMetadataJson());
            if (blank(event.getActorUsername())) event.setActorUsername(text(metadata, "username"));
            if (blank(event.getActorEmail())) event.setActorEmail(text(metadata, "email"));
            if (blank(event.getSessionId())) event.setSessionId(text(metadata, "sessionId"));
        } catch (Exception ignored) {
            // Non-JSON metadata remains valid log text and is still masked before persistence.
        }
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asText();
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }

    @GetMapping
    public Page<AuditEvent> list(
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String actorUsername,
            @RequestParam(required = false) String ipAddress,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Instant dateFrom,
            @RequestParam(required = false) Instant dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "eventTime,desc") String sort) {
        Specification<AuditEvent> spec = Specification.where(null);
        spec = equalsIgnoreCase(spec, "module", module);
        spec = equalsIgnoreCase(spec, "eventType", eventType);
        spec = equalsIgnoreCase(spec, "action", action);
        spec = equalsIgnoreCase(spec, "actorUsername", actorUsername);
        spec = equalsIgnoreCase(spec, "ipAddress", ipAddress);
        spec = equalsIgnoreCase(spec, "status", status);
        if (severity != null) spec = spec.and((r, q, cb) -> cb.equal(r.get("severity"), severity));
        if (dateFrom != null) spec = spec.and((r, q, cb) -> cb.greaterThanOrEqualTo(r.get("eventTime"), dateFrom));
        if (dateTo != null) spec = spec.and((r, q, cb) -> cb.lessThanOrEqualTo(r.get("eventTime"), dateTo));
        return repository.findAll(spec, PageRequest.of(Math.max(page, 0), boundedSize(size), parseSort(sort)));
    }

    @GetMapping("/{id}")
    public AuditEvent get(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Audit event not found: " + id));
    }

    private Specification<AuditEvent> equalsIgnoreCase(Specification<AuditEvent> spec, String field, String value) {
        if (value == null || value.isBlank()) return spec;
        return spec.and((r, q, cb) -> cb.equal(cb.lower(r.get(field)), value.toLowerCase()));
    }

    private int boundedSize(int size) { return Math.max(1, Math.min(size, 200)); }

    private Sort parseSort(String value) {
        String[] parts = value.split(",", 2);
        String field = switch (parts[0]) {
            case "eventTime", "createdAt", "module", "severity", "status", "actorUsername" -> parts[0];
            default -> "eventTime";
        };
        Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1])
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, field);
    }
}
