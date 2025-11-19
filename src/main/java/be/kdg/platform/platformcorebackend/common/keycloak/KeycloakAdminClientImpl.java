package be.kdg.platform.platformcorebackend.common.keycloak;

import be.kdg.platform.platformcorebackend.common.config.KeycloakAdminProperties;
import com.tngtech.archunit.thirdparty.com.google.common.net.HttpHeaders;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class KeycloakAdminClientImpl implements KeycloakAdminClient {

    private final WebClient webClient;
    private final KeycloakAdminProperties props;


    @Override
    public void addRealmRoleToUser(String keycloakUserId, String roleName) {
        String token = getAdminToken();

        Map<String, Object> roleRepresentation = getRoleRepresentation(roleName, token);

        String url = props.getServerUrl()
                + "/admin/realms/" + props.getRealm()
                + "/users/" + keycloakUserId + "/role-mappings/realm";

        webClient.post()
                .uri(url)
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

        Map<String, Object> roleRepresentation = getRoleRepresentation(roleName, token);

        String url = props.getServerUrl()
                + "/admin/realms/" + props.getRealm()
                + "/users/" + keycloakUserId + "/role-mappings/realm";

        webClient.method(HttpMethod.DELETE)
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(List.of(roleRepresentation))
                .retrieve()
                .toBodilessEntity()
                .block();
    }



    private String getAdminToken() {
        String tokenUrl = props.getServerUrl()
                + "/realms/" + props.getRealm()
                + "/protocol/openid-connect/token";

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", props.getClientId());
        form.add("client_secret", props.getClientSecret());

        return webClient.post()
                .uri(tokenUrl)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(form))
                .retrieve()
                .bodyToMono(Map.class)
                .map(body -> (String) body.get("access_token"))
                .block();
    }

    private Map<String, Object> getRoleRepresentation(String roleName, String token) {
        String url = props.getServerUrl()
                + "/admin/realms/" + props.getRealm()
                + "/roles/" + roleName;

        return webClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }
}
