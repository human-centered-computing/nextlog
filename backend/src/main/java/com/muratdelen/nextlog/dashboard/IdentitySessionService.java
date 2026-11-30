package com.muratdelen.nextlog.dashboard;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class IdentitySessionService {
    private static final Logger log = LoggerFactory.getLogger(IdentitySessionService.class);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration CACHE_DURATION = Duration.ofSeconds(10);

    private final ObjectMapper mapper;
    private final HttpClient client;
    private final String serverUrl;
    private final String realm;
    private final String clientId;
    private final String clientSecret;
    private final String monitoredClientId;
    private volatile OnlineUsersResponse cachedResponse;
    private volatile Instant cacheExpiresAt = Instant.EPOCH;

    public IdentitySessionService(
            ObjectMapper mapper,
            @Value("${nextlog.identity.server-url:http://nextid:8080}") String serverUrl,
            @Value("${nextlog.identity.realm:harranuniversity}") String realm,
            @Value("${nextlog.identity.client-id:nextlog-session-monitor}") String clientId,
            @Value("${nextlog.identity.client-secret:}") String clientSecret,
            @Value("${nextlog.identity.monitored-client-id:nextlife-web}") String monitoredClientId
    ) {
        this.mapper = mapper;
        this.client = HttpClient.newBuilder().connectTimeout(REQUEST_TIMEOUT).build();
        this.serverUrl = serverUrl.replaceAll("/+$", "");
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.monitoredClientId = monitoredClientId;
    }

    public OnlineUsersResponse onlineUsers() {
        Instant now = Instant.now();
        OnlineUsersResponse current = cachedResponse;
        if (current != null && now.isBefore(cacheExpiresAt)) {
            return current;
        }

        synchronized (this) {
            now = Instant.now();
            if (cachedResponse != null && now.isBefore(cacheExpiresAt)) {
                return cachedResponse;
            }

            cachedResponse = loadOnlineUsers();
            cacheExpiresAt = now.plus(CACHE_DURATION);
            return cachedResponse;
        }
    }

    private OnlineUsersResponse loadOnlineUsers() {
        if (clientSecret.isBlank()) {
            return OnlineUsersResponse.unavailable();
        }

        try {
            String accessToken = accessToken();
            String monitoredClientUuid = monitoredClientUuid(accessToken);
            JsonNode sessions = getJson(
                    "/admin/realms/" + encodePath(realm) + "/clients/" + encodePath(monitoredClientUuid)
                            + "/user-sessions?first=0&max=1000",
                    accessToken
            );

            Map<String, MutableOnlineUser> users = new LinkedHashMap<>();
            int sessionCount = 0;
            for (JsonNode session : sessions) {
                sessionCount++;
                String userId = text(session, "userId");
                String key = userId.isBlank() ? text(session, "username") : userId;
                users.computeIfAbsent(key, ignored -> new MutableOnlineUser(userId, text(session, "username")))
                        .addSession(session);
            }

            List<OnlineUserResponse> result = users.values().stream()
                    .map(MutableOnlineUser::toResponse)
                    .sorted(Comparator.comparing(OnlineUserResponse::lastAccessAt).reversed())
                    .toList();
            return new OnlineUsersResponse(true, result.size(), sessionCount, Instant.now(), result);
        } catch (Exception exception) {
            log.warn("Keycloak active sessions could not be loaded: {}", exception.getMessage());
            return OnlineUsersResponse.unavailable();
        }
    }

    private String accessToken() throws Exception {
        String body = "grant_type=client_credentials"
                + "&client_id=" + encodeForm(clientId)
                + "&client_secret=" + encodeForm(clientSecret);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + "/realms/" + encodePath(realm) + "/protocol/openid-connect/token"))
                .timeout(REQUEST_TIMEOUT)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        JsonNode response = sendJson(request);
        String token = text(response, "access_token");
        if (token.isBlank()) {
            throw new IllegalStateException("Keycloak did not return an access token");
        }
        return token;
    }

    private String monitoredClientUuid(String accessToken) throws Exception {
        JsonNode clients = getJson(
                "/admin/realms/" + encodePath(realm) + "/clients?clientId=" + encodeForm(monitoredClientId)
                        + "&first=0&max=2",
                accessToken
        );
        if (!clients.isArray() || clients.isEmpty()) {
            throw new IllegalStateException("Monitored Keycloak client was not found");
        }
        return text(clients.get(0), "id");
    }

    private JsonNode getJson(String path, String accessToken) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + path))
                .timeout(REQUEST_TIMEOUT)
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();
        return sendJson(request);
    }

    private JsonNode sendJson(HttpRequest request) throws Exception {
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("Keycloak returned HTTP " + response.statusCode());
        }
        return mapper.readTree(response.body());
    }

    private String text(JsonNode node, String field) {
        return node.path(field).asText("");
    }

    private String encodeForm(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String encodePath(String value) {
        return encodeForm(value).replace("+", "%20");
    }

    private static final class MutableOnlineUser {
        private final String userId;
        private final String username;
        private String ipAddress = "";
        private Instant sessionStartedAt = Instant.MAX;
        private Instant lastAccessAt = Instant.EPOCH;
        private final List<String> clients = new ArrayList<>();

        private MutableOnlineUser(String userId, String username) {
            this.userId = userId;
            this.username = username;
        }

        private void addSession(JsonNode session) {
            Instant startedAt = Instant.ofEpochMilli(session.path("start").asLong(0));
            Instant accessedAt = Instant.ofEpochMilli(session.path("lastAccess").asLong(0));
            if (startedAt.isBefore(sessionStartedAt)) {
                sessionStartedAt = startedAt;
            }
            if (accessedAt.isAfter(lastAccessAt)) {
                lastAccessAt = accessedAt;
                ipAddress = session.path("ipAddress").asText("");
            }
            session.path("clients").elements().forEachRemaining(client -> {
                String value = client.asText("");
                if (!value.isBlank() && !clients.contains(value)) {
                    clients.add(value);
                }
            });
        }

        private OnlineUserResponse toResponse() {
            Instant startedAt = sessionStartedAt.equals(Instant.MAX) ? Instant.EPOCH : sessionStartedAt;
            return new OnlineUserResponse(userId, username, ipAddress, startedAt, lastAccessAt, List.copyOf(clients));
        }
    }
}
