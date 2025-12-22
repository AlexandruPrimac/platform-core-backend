package be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.dto;

import java.util.List;

/**
 * Chess game registered message.
 * Received when chess game registers with the platform.
 * Contains achievement definitions for auto-sync.
 * Routing key: game.registered
 */
public record ChessGameRegisteredMessage(
        String registrationId,
        String frontendUrl,
        String pictureUrl,
        List<ChessAchievementDefinition> availableAchievements,
        String messageType,
        String timestamp
) {
    /**
     * Chess achievement definition from registration message.
     */
    public record ChessAchievementDefinition(
            String code,
            String description
    ) {
    }
}
