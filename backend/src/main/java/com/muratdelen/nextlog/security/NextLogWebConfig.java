package com.muratdelen.nextlog.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class NextLogWebConfig implements WebMvcConfigurer {

    private final NextLogIngestApiKeyInterceptor ingestApiKeyInterceptor;

    public NextLogWebConfig(NextLogIngestApiKeyInterceptor ingestApiKeyInterceptor) {
        this.ingestApiKeyInterceptor = ingestApiKeyInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(ingestApiKeyInterceptor)
                .addPathPatterns(
                        "/api/audit-events",
                        "/api/audit-events/**",
                        "/api/developer-incidents",
                        "/api/developer-incidents/**",
                        "/api/application-logs",
                        "/api/application-logs/**"
                );
    }
}
