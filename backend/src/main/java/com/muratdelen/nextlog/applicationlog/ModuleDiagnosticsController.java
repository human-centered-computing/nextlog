package com.muratdelen.nextlog.applicationlog;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;

@RestController
class ModuleDiagnosticsController {
    private static final Pattern RELEASE = Pattern.compile("[0-9]{1,5}\\.[0-9]{1,5}\\.[0-9]{1,5}(?:-SNAPSHOT|-(?:rc|beta|alpha)\\.[0-9]{1,5})?");
    private final ApplicationLogRepository repository;
    private final String nextVoiceKey;
    private final NextShieldDiagnosticsPolicy policy;

    ModuleDiagnosticsController(ApplicationLogRepository repository, NextShieldDiagnosticsPolicy policy,
            @Value("${NEXTVOICE_DIAGNOSTICS_KEY:}") String nextVoiceKey) {
        this.repository = repository;
        this.policy = policy;
        this.nextVoiceKey = nextVoiceKey;
    }

    @PostMapping(path = "/api/module-diagnostics/nextvoice", consumes = "text/plain")
    ResponseEntity<Void> nextVoice(HttpServletRequest request,
            @RequestHeader(name = "X-NextLog-Diagnostic-Key", required = false) String supplied,
            @RequestHeader(name = "X-NextLog-Module-Version", required = false) String version) throws IOException {
        if (nextVoiceKey.isBlank() || supplied == null ||
                !MessageDigest.isEqual(nextVoiceKey.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        // This API accepts only an exact registered event code, never user or exception data.
        var bytes = request.getInputStream().readNBytes(65);
        if (bytes.length > 64) return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).build();
        String code = new String(bytes, StandardCharsets.US_ASCII);
        var reason = policy.lookup("nextvoice", code);
        if (reason == null) return ResponseEntity.badRequest().build();
        var log = new ApplicationLog();
        log.setModule(reason.module());
        log.setLevel(reason.severity());
        log.setLogger(reason.component());
        log.setMessage(reason.message());
        String release = version != null && version.length() <= 32 && RELEASE.matcher(version).matches()
                ? ",\"moduleVersion\":\"" + version + "\"" : "";
        log.setMetadataJson("{\"code\":\"" + code + "\",\"dependency\":\"" + reason.dependency() + "\",\"status\":" + reason.status() + release + "}");

        repository.save(log);
        return ResponseEntity.noContent().build();
    }
}
