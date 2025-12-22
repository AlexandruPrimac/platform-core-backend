package be.kdg.platform.platformcorebackend.security.port;

import java.util.UUID;

/**
 * Use case interface for selecting a user role.
 * Assigns a role (player or developer) to a user in the identity provider.
 */
public interface SelectDeveloperRoleUseCase {
    void selectRole(UUID userId, String role);
}
