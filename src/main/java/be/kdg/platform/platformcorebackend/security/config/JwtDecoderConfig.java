package be.kdg.platform.platformcorebackend.security.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.*;

import java.util.Arrays;
import java.util.List;

/**
 * Custom JWT Decoder configuration to handle multiple issuers.
 *
 * <p>Problem: In Docker environments, tokens are issued with different hostnames:
 * <ul>
 *   <li>Frontend (browser) gets tokens from: http://localhost:8180/realms/platform-core</li>
 *   <li>Backend expects tokens from: http://idp_keycloak:8080/realms/platform-core</li>
 * </ul>
 * This causes issuer validation to fail with "The iss claim is not valid"
 * </p>
 *
 * <p>Solution: Accept both localhost:8180 and idp_keycloak:8080 as valid issuers</p>
 *
 * <p>This configuration is used by:
 * <ul>
 *   <li>Spring Security OAuth2 Resource Server (HTTP endpoints)</li>
 *   <li>JwtStompChannelInterceptor (WebSocket authentication)</li>
 * </ul>
 * </p>
 */
@Slf4j
@Configuration
public class JwtDecoderConfig {

    private static final String CLASS_NAME = JwtDecoderConfig.class.getSimpleName();

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
    private String jwkSetUri;

    /**
     * Creates a JwtDecoder that accepts multiple issuers.
     *
     * @return configured JwtDecoder with multi-issuer validation
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        log.info("[{}] Configuring JWT decoder with JWK Set URI: {}", CLASS_NAME, jwkSetUri);

        NimbusJwtDecoder jwtDecoder;
        try {
            jwtDecoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        } catch (Exception e) {
            log.error("[{}] Failed to build NimbusJwtDecoder using jwkSetUri={}", CLASS_NAME, jwkSetUri, e);
            throw e;
        }

        List<String> validIssuers = Arrays.asList(
                "http://localhost:8180/realms/platform-core",
                "http://idp_keycloak:8080/realms/platform-core",
                "http://127.0.0.1:8180/realms/platform-core",
                "https://lemur-11.cloud-iam.com/auth/realms/integration-5"
        );

        log.info("[{}] Valid issuers: {}", CLASS_NAME, validIssuers);

        OAuth2TokenValidator<Jwt> multiIssuerValidator = token -> {
            String issuer = token.getIssuer() != null ? token.getIssuer().toString() : null;

            log.debug("[{}] Validating issuer: {}", CLASS_NAME, issuer);

            if (issuer != null && validIssuers.contains(issuer)) {
                log.debug("[{}] Issuer '{}' accepted", CLASS_NAME, issuer);
                return OAuth2TokenValidatorResult.success();
            }

            log.warn("[{}] Issuer '{}' rejected. Expected: {}", CLASS_NAME, issuer, validIssuers);
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token",
                            "Invalid issuer: " + issuer + ". Expected one of: " + validIssuers,
                            null)
            );
        };


        // Add timestamp validation
        OAuth2TokenValidator<Jwt> timestampValidator = new JwtTimestampValidator();

        // Combine validators
        OAuth2TokenValidator<Jwt> combinedValidator = new DelegatingOAuth2TokenValidator<>(
                multiIssuerValidator,
                timestampValidator
        );

        jwtDecoder.setJwtValidator(combinedValidator);

        log.info("[{}] JWT decoder setup complete", CLASS_NAME);

        return jwtDecoder;
    }
}