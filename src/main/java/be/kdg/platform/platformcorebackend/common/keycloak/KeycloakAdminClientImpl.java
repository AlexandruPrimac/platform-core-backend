package be.kdg.platform.platformcorebackend.common.keycloak;

import be.kdg.platform.platformcorebackend.common.config.KeycloakAdminProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

/**
 * Adapter implementation for Keycloak Admin REST API operations.
 * <p>
 * Manages user realm roles by interacting with Keycloak using the Admin API.
 * Authenticates using client credentials and performs role management operations.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KeycloakAdminClientImpl implements KeycloakAdminClient {

    private final WebClient keycloakWebClient;
    private final KeycloakAdminProperties props;

    @Override
    public void addRealmRoleToUser(String keycloakUserId, String roleName) {
        String token = getAdminToken();

        log.debug("[KC] Client Id: {}", props.getClientId());
        log.debug("[KC] Client Realm: {}", props.getRealm());
        log.debug("[KC] Client ServerURL (baseUrl): {}", props.getServerUrl());

        Map<String, Object> roleRepresentation = getRoleRepresentation(roleName, token);

        String path = "/admin/realms/" + props.getRealm()
                + "/users/" + keycloakUserId + "/role-mappings/realm";

        keycloakWebClient.post()
                .uri(path)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(List.of(roleRepresentation))
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    @Override
    public void removeRealmRoleToUser(String keycloakUserId, String roleName) {
        String token = getAdminToken();

        log.debug("[KC] Client Id: {}", props.getClientId());
        log.debug("[KC] Client Realm: {}", props.getRealm());
        log.debug("[KC] Client ServerURL (baseUrl): {}", props.getServerUrl());

        Map<String, Object> roleRepresentation = getRoleRepresentation(roleName, token);

        String path = "/admin/realms/" + props.getRealm()
                + "/users/" + keycloakUserId + "/role-mappings/realm";

        keycloakWebClient.method(HttpMethod.DELETE)
                .uri(path)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(List.of(roleRepresentation))
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    private String getAdminToken() {
        String path = "/realms/" + props.getRealm()
                + "/protocol/openid-connect/token";

        log.debug("[KC] Requesting admin token at path: {}", path);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", props.getClientId());
        form.add("client_secret", props.getClientSecret());

        return keycloakWebClient.post()
                .uri(path)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(form))
                .retrieve()
                .bodyToMono(Map.class)
                .map(body -> (String) body.get("access_token"))
                .block();
    }

    private Map<String, Object> getRoleRepresentation(String roleName, String token) {
        String path = "/admin/realms/" + props.getRealm()
                + "/roles/" + roleName;

        log.debug("[KC] Fetching role representation from path: {}", path);

        return keycloakWebClient.get()
                .uri(path)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }
}
