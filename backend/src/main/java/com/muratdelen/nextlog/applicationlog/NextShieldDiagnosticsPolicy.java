package com.muratdelen.nextlog.applicationlog;

import com.muratdelen.nextlog.common.Severity;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Pinned NextShield policy, not arbitrary metadata supplied by an event producer. */
@Component
final class NextShieldDiagnosticsPolicy {
    record Event(String module, String code, Severity severity, String component, String message,
                 String dependency, int status) {}
    private static final Set<String> FIELDS = Set.of(
            "module", "code", "severity", "component", "message", "dependency", "httpStatus");
    private final Map<String, Event> events;

    NextShieldDiagnosticsPolicy(ObjectMapper mapper) throws IOException {
        var artifact = new ClassPathResource("nextshield/diagnostics-v1.json");
        try (var input = artifact.getInputStream()) {
            events = read(mapper.readTree(input));
        }
    }

    private static Map<String, Event> read(JsonNode root) {
        if (root.path("schemaVersion").asInt(-1) != 1 || !root.path("events").isArray())
            throw new IllegalArgumentException("Unsupported NextShield diagnostics policy");
        var events = new HashMap<String, Event>();
        for (JsonNode row : root.path("events")) {
            String module = require(row, "module", "next[a-z0-9-]{1,40}");
            String code = require(row, "code", "[A-Z][A-Z0-9_]{1,63}");
            String severity = require(row, "severity", "WARN|ERROR");
            String component = require(row, "component", "[a-z0-9][a-z0-9.-]{1,95}");
            String message = require(row, "message", "[A-Za-z0-9 .,-]{1,180}");
            String dependency = require(row, "dependency", "next[a-z0-9-]{1,40}");
            int status = row.path("httpStatus").asInt(-1);
            if (!row.isObject() || row.size() != FIELDS.size() || !row.path("httpStatus").isIntegralNumber()
                    || status < 400 || status > 599 || !component.startsWith(module + ".") ||
                    events.putIfAbsent(module + ":" + code,
                            new Event(module, code, Severity.valueOf(severity), component, message, dependency, status)) != null)
                throw new IllegalArgumentException("Invalid NextShield diagnostic event");
        }
        if (events.isEmpty()) throw new IllegalArgumentException("Empty NextShield diagnostics policy");
        return Map.copyOf(events);
    }

    private static String require(JsonNode row, String field, String pattern) {
        var value = row.path(field);
        if (!value.isString() || !value.asText().matches(pattern))
            throw new IllegalArgumentException("Invalid NextShield diagnostics field");
        return value.asText();
    }

    Event lookup(String authenticatedModule, String code) {
        return events.get(authenticatedModule + ":" + code);
    }
}
