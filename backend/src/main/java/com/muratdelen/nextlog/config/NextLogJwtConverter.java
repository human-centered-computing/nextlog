package com.muratdelen.nextlog.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.*;

public class NextLogJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Set<String> values = new HashSet<>();
        Object scope = jwt.getClaims().get("scope");
        if (scope instanceof String text) values.addAll(Arrays.asList(text.split(" ")));
        addRoles(values, jwt.getClaims().get("realm_access"));
        Object resources = jwt.getClaims().get("resource_access");
        if (resources instanceof Map<?, ?> map) map.values().forEach(value -> addRoles(values, value));
        var authorities = values.stream().map(SimpleGrantedAuthority::new).toList();
        return new JwtAuthenticationToken(jwt, authorities, jwt.getClaimAsString("preferred_username"));
    }

    private void addRoles(Set<String> values, Object claim) {
        if (!(claim instanceof Map<?, ?> map)) return;
        Object roles = map.get("roles");
        if (roles instanceof Collection<?> collection) {
            collection.stream().filter(String.class::isInstance).map(String.class::cast).forEach(values::add);
        }
    }
}
