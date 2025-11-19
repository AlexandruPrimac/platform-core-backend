package be.kdg.platform.platformcorebackend.security.keycloak;

public interface KeycloakAdminClient {
    void addRealmRoleToUser(String keycloakUserId, String roleName);
}