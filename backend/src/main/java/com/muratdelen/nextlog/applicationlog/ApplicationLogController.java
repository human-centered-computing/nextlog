package com.muratdelen.nextlog.applicationlog;

import com.muratdelen.nextlog.common.SensitiveDataMasker;
import com.muratdelen.nextlog.common.Severity;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/application-logs")
public class ApplicationLogController {
    private final ApplicationLogRepository repository;
    private final SensitiveDataMasker masker;

    public ApplicationLogController(ApplicationLogRepository repository, SensitiveDataMasker masker) {
        this.repository = repository;
        this.masker = masker;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationLog create(@RequestBody ApplicationLog log) {
        if (log.getLogTime() == null) log.setLogTime(Instant.now());
        if (log.getLevel() == null) log.setLevel(Severity.INFO);
        log.setMessage(masker.mask(log.getMessage()));
        log.setStackTrace(masker.mask(log.getStackTrace()));
        log.setMetadataJson(masker.mask(log.getMetadataJson()));
        return repository.save(log);
    }

    @GetMapping
    public Page<ApplicationLog> list(
            @RequestParam(required = false) String module,
            @RequestParam(required = false) Severity level,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String requestId,
            @RequestParam(required = false) Instant dateFrom,
            @RequestParam(required = false) Instant dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Specification<ApplicationLog> spec = Specification.unrestricted();
        if (module != null && !module.isBlank()) spec = spec.and((r, q, cb) ->
                cb.equal(cb.lower(r.get("module")), module.toLowerCase()));
        if (username != null && !username.isBlank()) spec = spec.and((r, q, cb) ->
                cb.equal(cb.lower(r.get("username")), username.toLowerCase()));
        if (requestId != null && !requestId.isBlank()) spec = spec.and((r, q, cb) ->
                cb.equal(r.get("requestId"), requestId));
        if (level != null) spec = spec.and((r, q, cb) -> cb.equal(r.get("level"), level));
        if (dateFrom != null) spec = spec.and((r, q, cb) -> cb.greaterThanOrEqualTo(r.get("logTime"), dateFrom));
        if (dateTo != null) spec = spec.and((r, q, cb) -> cb.lessThanOrEqualTo(r.get("logTime"), dateTo));
        return repository.findAll(spec, PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 200)),
                Sort.by(Sort.Direction.DESC, "logTime")));
    }

    @GetMapping("/{id}")
    public ApplicationLog get(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Application log not found: " + id));
    }
}
