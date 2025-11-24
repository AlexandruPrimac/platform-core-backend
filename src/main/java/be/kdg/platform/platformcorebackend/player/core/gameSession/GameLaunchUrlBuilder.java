package be.kdg.platform.platformcorebackend.player.core.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameLaunchUrlBuilder {

    private static final String DEFAULT_GAME_HOST = "http://localhost:9001/play";

    private final LoadGameCatalogPort loadGameCatalogPort;
    private final GameSessionTokenGenerator tokenGenerator;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String buildLaunchUrl(GameSession session) {

        // Lookup base URL (currently using DEFAULT instead of catalog)
        //String baseUrl = loadGameCatalogPort....
        String baseUrl = DEFAULT_GAME_HOST;

        // Generate token for SSO
        String token = tokenGenerator.generateToken(session);

        // Encode players to JSON → URL encode
        String playersJson;
        try {
            playersJson = objectMapper.writeValueAsString(session.getPlayers());
        } catch (Exception e) {
            throw new RuntimeException("Could not serialize players to JSON", e);
        }

        String encodedPlayers = URLEncoder.encode(playersJson, StandardCharsets.UTF_8);

        // Encode callback URL
        String encodedCallback = URLEncoder.encode(session.getCallbackUrl(), StandardCharsets.UTF_8);

        // Build final URL
        String finalUrl = baseUrl +
                "?matchId=" + session.getGameMatchId().id() +
                "&gameId=" + session.getGameId().id() +
                "&mode=" + session.getGameSessionMode().name() +
                "&players=" + encodedPlayers +
                "&callback=" + encodedCallback +
                "&token=" + token;

        log.debug("GameLaunchUrlBuilder: Launch URL built → {}", finalUrl);
        return finalUrl;
    }
}
