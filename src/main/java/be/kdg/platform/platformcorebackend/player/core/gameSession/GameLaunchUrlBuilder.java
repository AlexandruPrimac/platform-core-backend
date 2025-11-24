package be.kdg.platform.platformcorebackend.player.core.gameSession;


import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameLaunchUrlBuilder {

    private static final String DEFAULT_GAME_HOST = "http://localhost:9001/play";


    private final LoadGameCatalogPort loadGameCatalogPort;
    private final GameSessionTokenGenerator tokenGenerator;

    public String buildLaunchUrl(GameSession session) {

        // 1. Lookup game config
        var gameEntry = loadGameCatalogPort.findById(session.getGameId())
                .orElseThrow(() -> new IllegalStateException(
                        "GameLaunchUrlBuilder: GameId %s not found in catalog".formatted(session.getGameId().id())
                ));

        // 2. The game host / base launch URL comes from the catalog!
        //String baseUrl = gameEntry.launchUrlTemplate();
        String baseUrl = DEFAULT_GAME_HOST;

        // 3. Generate SSO token
        String token = tokenGenerator.generateToken(session);

        // 4. Build the final launch URL
        String finalUrl =
                baseUrl +
                        "?matchId=" + session.getGameMatchId().id() +
                        "&token=" + token +
                        "&callback=" + session.getCallbackUrl();

        log.debug("GameLaunchUrlBuilder: Launch URL built: {}", finalUrl);
        return finalUrl;
    }
}




