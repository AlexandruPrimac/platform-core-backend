package be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.enums.AIDifficulty;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionPlayerType;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionSide;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

/**
 * Record representing game session player.
 */
public record GameSessionPlayer(
        PlayerId playerId,
        GameSessionPlayerType type,
        AIDifficulty difficulty,
        GameSessionSide side,
        String playerUrl
) {
}