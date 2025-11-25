package be.kdg.platform.platformcorebackend.player.core.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionSide;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PlayerGameUrlBuilder {

    private final LoadGameCatalogPort loadGameCatalogPort;
    private final LoadPlayerPort loadPlayerPort;

    /**
     * Build a launch URL for a single player.
     */
    public String buildLaunchUrl(GameId gameId, GameMatchId matchId, GameSessionSide side, PlayerId playerId) {

        String baseUrl = loadGameCatalogPort.findHostUrlById(gameId);

        int playerNumber = side.getNumber();

        // Load full Player to get display name
        Player player = loadPlayerPort.findById(playerId)
                .orElseThrow(() -> new IllegalStateException(
                        "Player not found for id: " + playerId.id()
                ));

        String encodedName = URLEncoder.encode(
                player.getPlayerInfo().name(),
                StandardCharsets.UTF_8
        );

        String url = String.format(
                "%s?gameId=%s&sessionId=%s&player=%d&playerId=%s&name=%s",
                baseUrl,
                gameId.id(),
                matchId.id(),
                playerNumber,
                playerId.id(),
                encodedName
        );

        log.debug("Player launch URL built → {}", url);
        return url;
    }

    /**
     * Convenience: Build URLs for all players in an existing session.
     * (Useful if you ever need it after the session is created.)
     */
    public List<String> buildAllPlayerUrls(GameSession session) {
        GameId gameId = session.getGameId();
        GameMatchId matchId = session.getGameMatchId();

        return session.getPlayers().stream()
                .map(p -> buildLaunchUrl(
                        gameId,
                        matchId,
                        p.side(),
                        p.playerId()
                ))
                .toList();
    }
}
