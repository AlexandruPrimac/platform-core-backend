package be.kdg.platform.platformcorebackend.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuration for HTTP clients used to communicate with external services.
 * <p>
 * Provides WebClient for reactive HTTP calls to Keycloak and RestTemplate for synchronous HTTP calls.
 */
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient keycloakWebClient(KeycloakAdminProperties props) {
        return WebClient.builder()
                .baseUrl(props.getServerUrl())
                .build();
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
