package be.kdg.platform.platformcorebackend.player.domain.valueObjects.player;


import java.util.List;

/**
 * Record representing player games view.
 */
public record PlayerGamesView(
        List<PlayerGameView> games
) {
}