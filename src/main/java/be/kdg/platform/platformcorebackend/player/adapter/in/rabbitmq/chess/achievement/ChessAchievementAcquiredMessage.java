package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.achievement;

/**
 * Chess achievement acquired message.
 * Received when a player unlocks an achievement during a chess game.
 * Routing key: achievement.acquired
 */
public record ChessAchievementAcquiredMessage(
        String gameId,
        String playerId,
        String playerName,
        String achievementType,
        String achievementDescription,
        String messageType,
        String timestamp
) {
}
