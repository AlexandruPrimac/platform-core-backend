package be.kdg.platform.platformcorebackend.security.core;

import be.kdg.platform.platformcorebackend.common.keycloak.KeycloakAdminClient;
import be.kdg.platform.platformcorebackend.security.port.SelectDeveloperRoleUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

/**
 * Use case implementation for selecting a user role (player or developer).
 * Updates the user's role in Keycloak and removes default roles.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SelectDeveloperRoleUseCaseImpl implements SelectDeveloperRoleUseCase {

    private static final String CLASS_NAME = SelectDeveloperRoleUseCaseImpl.class.getSimpleName();
    private static final Set<String> ALLOWED_ROLES = Set.of("player", "developer");

    private final KeycloakAdminClient keycloakAdminClient;

    @Transactional
    public void selectRole(UUID userId, String role) {
        if (!ALLOWED_ROLES.contains(role)) {
            throw new IllegalArgumentException("Invalid role: " + role);
        }

        keycloakAdminClient.addRealmRoleToUser(userId.toString(), role);

        keycloakAdminClient.removeRealmRoleToUser(userId.toString(), "no_role");
        keycloakAdminClient.removeRealmRoleToUser(userId.toString(), "default-roles-keepdishesgoing");

        log.info("[{}] Assigned role '{}' to user {}", CLASS_NAME, role, userId);
    }
}
