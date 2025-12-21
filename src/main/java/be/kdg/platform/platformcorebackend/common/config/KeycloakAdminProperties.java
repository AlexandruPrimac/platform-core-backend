package be.kdg.platform.platformcorebackend.common.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for Keycloak admin client access.
 * <p>
 * Loads Keycloak admin credentials from application properties
 * and validates that all required properties are configured on startup.
 */
@Slf4j
@Configuration
@ConfigurationProperties(prefix = "keycloak.admin")
@Getter
@Setter
public class KeycloakAdminProperties {

    private static final String CLASS_NAME = KeycloakAdminProperties.class.getSimpleName();

    private String serverUrl;
    private String realm;
    private String clientId;
    private String clientSecret;

    @PostConstruct
    void validate() {
        log.info("[{}] Loaded config: serverUrl='{}', realm='{}', clientId='{}'",
                CLASS_NAME, serverUrl, realm, clientId);

        if (serverUrl == null || realm == null || clientId == null || clientSecret == null) {
            throw new IllegalStateException(
                    "Keycloak admin properties are not fully configured. " +
                            "Check keycloak.admin.* properties / active profile / env vars."
            );
        }
    }

}
