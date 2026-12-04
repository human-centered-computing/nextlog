package com.muratdelen.nextlog.incident;

import com.muratdelen.nextlog.common.Severity;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/developer-incidents")
public class DeveloperIncidentController {
    private final DeveloperIncidentRepository repository;
    private final DeveloperIncidentService service;

    public DeveloperIncidentController(DeveloperIncidentRepository repository, DeveloperIncidentService service) {
        this.repository = repository;
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeveloperIncident create(@Valid @RequestBody IncidentCreateRequest request) { return service.create(request); }

    @GetMapping
    public Page<DeveloperIncident> list(
            @RequestParam(required = false) String module,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String ipAddress,
            @RequestParam(required = false) String requestId,
            @RequestParam(required = false) String correlationId,
            @RequestParam(required = false) Instant dateFrom,
            @RequestParam(required = false) Instant dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "incidentTime,desc") String sort) {
        Specification<DeveloperIncident> spec = Specification.unrestricted();
        spec = eq(spec, "module", module);
        spec = eq(spec, "username", username);
        spec = eq(spec, "ipAddress", ipAddress);
        spec = eq(spec, "requestId", requestId);
        spec = eq(spec, "correlationId", correlationId);
        if (severity != null) spec = spec.and((r, q, cb) -> cb.equal(r.get("severity"), severity));
        if (status != null) spec = spec.and((r, q, cb) -> cb.equal(r.get("status"), status));
        if (dateFrom != null) spec = spec.and((r, q, cb) -> cb.greaterThanOrEqualTo(r.get("incidentTime"), dateFrom));
        if (dateTo != null) spec = spec.and((r, q, cb) -> cb.lessThanOrEqualTo(r.get("incidentTime"), dateTo));
        return repository.findAll(spec, PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 200)),
                parseSort(sort)));
    }

    @GetMapping("/{id}")
    public DeveloperIncident get(@PathVariable Long id) { return service.findIncident(id); }

    @GetMapping(value = "/live", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter live() { return service.liveStream(); }

    @PostMapping("/{id}/read")
    public DeveloperIncident read(@PathVariable Long id, @Valid @RequestBody IncidentReadRequest request) {
        return service.markRead(id, request);
    }

    @PostMapping("/{id}/actions")
    @ResponseStatus(HttpStatus.CREATED)
    public DeveloperIncidentAction action(@PathVariable Long id, @Valid @RequestBody IncidentActionRequest request) {
        return service.addAction(id, request);
    }

    @GetMapping("/{id}/actions")
    public List<DeveloperIncidentAction> actions(@PathVariable Long id) { return service.actions(id); }

    @PostMapping("/{id}/resolve")
    public DeveloperIncident resolve(@PathVariable Long id, @Valid @RequestBody IncidentResolveRequest request) {
        return service.resolve(id, request);
    }

    @PostMapping("/{id}/start")
    public DeveloperIncident start(@PathVariable Long id, @Valid @RequestBody IncidentTransitionRequest request) {
        return service.transition(id, IncidentStatus.IN_PROGRESS, request);
    }

    @PostMapping("/{id}/reopen")
    public DeveloperIncident reopen(@PathVariable Long id, @Valid @RequestBody IncidentTransitionRequest request) {
        return service.transition(id, IncidentStatus.REOPENED, request);
    }

    @PostMapping("/{id}/ignore")
    public DeveloperIncident ignore(@PathVariable Long id, @Valid @RequestBody IncidentTransitionRequest request) {
        return service.transition(id, IncidentStatus.IGNORED, request);
    }

    private Specification<DeveloperIncident> eq(Specification<DeveloperIncident> spec, String field, String value) {
        if (value == null || value.isBlank()) return spec;
        return spec.and((r, q, cb) -> cb.equal(cb.lower(r.get(field)), value.toLowerCase()));
    }

    private Sort parseSort(String value) {
        String[] parts = value.split(",", 2);
        String field = switch (parts[0]) {
            case "incidentTime", "createdAt", "updatedAt", "module", "severity", "status" -> parts[0];
            default -> "incidentTime";
        };
        return Sort.by(parts.length > 1 && "asc".equalsIgnoreCase(parts[1])
                ? Sort.Direction.ASC : Sort.Direction.DESC, field);
    }
}
