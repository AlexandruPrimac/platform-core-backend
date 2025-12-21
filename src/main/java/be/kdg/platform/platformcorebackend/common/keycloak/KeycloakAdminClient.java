package be.kdg.platform.platformcorebackend.common.keycloak;

/**
 * Port for managing Keycloak user roles via the Keycloak Admin REST API.
 * <p>
 * Provides operations to add and remove realm roles from users.
 */
public interface KeycloakAdminClient {
    void addRealmRoleToUser(String keycloakUserId, String roleName);
    void removeRealmRoleToUser(String keycloakUserId, String roleName);
}