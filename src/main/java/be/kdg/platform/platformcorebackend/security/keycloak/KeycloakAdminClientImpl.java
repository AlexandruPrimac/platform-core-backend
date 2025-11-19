package be.kdg.platform.platformcorebackend.security.keycloak;

import be.kdg.platform.platformcorebackend.security.config.KeycloakAdminProperties;
import com.tngtech.archunit.thirdparty.com.google.common.net.HttpHeaders;
import lombok.RequiredArgsConstructor;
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
        String adminToken = getAdminToken();

        String baseUrl = props.getServerUrl() + "/admin/realms/" + props.getRealm();

        List<Map<String, String>> body = List.of(Map.of("name", roleName));

        webClient.post()
                .uri(baseUrl + "/users/" + keycloakUserId + "/role-mappings/realm")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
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
}
