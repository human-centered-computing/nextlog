package com.muratdelen.nextlog.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    @ConditionalOnProperty(
            name = "nextlog.security.enabled",
            havingValue = "false",
            matchIfMissing = true
    )
    public SecurityFilterChain disabledSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .build();
    }

    @Bean
    @ConditionalOnProperty(
            name = "nextlog.security.enabled",
            havingValue = "true"
    )
    public SecurityFilterChain enabledSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/info",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/api-docs/**",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.POST,
                                "/api/audit-events", "/api/developer-incidents", "/api/application-logs",
                                "/api/module-diagnostics/nextvoice").permitAll()
                        .requestMatchers("/api/security/**").hasAnyAuthority("nextlog.security.view", "nextlog.admin")
                        .requestMatchers(org.springframework.http.HttpMethod.POST,
                                "/api/developer-incidents/*/**").hasAnyAuthority("nextlog.incident.manage", "nextlog.admin")
                        .requestMatchers("/api/audit-events/**").hasAnyAuthority(
                                "nextlog.view", "nextlog.audit.view", "nextlog.admin")
                        .requestMatchers("/api/developer-incidents/**").hasAnyAuthority(
                                "nextlog.view", "nextlog.incident.view", "nextlog.incident.manage", "nextlog.admin")
                        .requestMatchers("/api/dashboard/**", "/api/application-logs/**").hasAnyAuthority(
                                "nextlog.view", "nextlog.admin")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
                        jwt.jwtAuthenticationConverter(new NextLogJwtConverter())))
                .build();
    }
}
