package be.kdg.platform.platformcorebackend.security.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Converts Keycloak realm roles from JWT tokens into Spring Security GrantedAuthorities.
 * Extracts roles from the "realm_access.roles" claim in the JWT token.
 */
public class KeycloackRealmRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final String CLASS_NAME = KeycloackRealmRoleConverter.class.getSimpleName();

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        final Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");
        return ((List<String>) realmAccess.get("roles")).stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());
    }
}
