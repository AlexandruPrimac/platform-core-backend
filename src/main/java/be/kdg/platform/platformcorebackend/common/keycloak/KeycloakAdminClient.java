package be.kdg.platform.platformcorebackend.common.keycloak;

public interface KeycloakAdminClient {
    void addRealmRoleToUser(String keycloakUserId, String roleName);
    void removeRealmRoleToUser(String keycloakUserId, String roleName);
}