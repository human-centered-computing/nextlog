package com.muratdelen.nextlog.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class NextLogIngestApiKeyInterceptor implements HandlerInterceptor {

    private static final String HEADER_NAME = "X-NextLog-Api-Key";

    @Value("${nextlog.ingest.security-enabled:false}")
    private boolean securityEnabled;

    @Value("${nextlog.ingest.api-key:}")
    private String apiKey;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!securityEnabled) {
            return true;
        }

        if (!isProtectedWriteRequest(request)) {
            return true;
        }

        if (!hasText(apiKey)) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.setContentType("application/json");
            response.getWriter().write("""
                    {
                      "title": "NextLog ingest security is not configured",
                      "status": 503,
                      "detail": "NEXTLOG_INGEST_API_KEY is required."
                    }
                    """);
            return false;
        }

        String incomingApiKey = request.getHeader(HEADER_NAME);

        if (!apiKey.equals(incomingApiKey)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("""
                    {
                      "title": "Unauthorized",
                      "status": 401,
                      "detail": "Missing or invalid NextLog API key."
                    }
                    """);
            return false;
        }

        return true;
    }

    private boolean isProtectedWriteRequest(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getRequestURI();

        boolean writeMethod =
                "POST".equalsIgnoreCase(method)
                        || "PUT".equalsIgnoreCase(method)
                        || "PATCH".equalsIgnoreCase(method)
                        || "DELETE".equalsIgnoreCase(method);

        if (!writeMethod) {
            return false;
        }

        return path.equals("/api/audit-events")
                || path.equals("/api/developer-incidents")
                || path.equals("/api/application-logs");
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
