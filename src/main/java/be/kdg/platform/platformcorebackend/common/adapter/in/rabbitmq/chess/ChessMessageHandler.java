package be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess;

import be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.dto.*;

/**
 * Handler interface for chess game messages.
 * Each bounded context implements this interface to handle chess messages relevant to their domain.
 * <p>
 * Implementations should return true if they handled the message, false if they ignored it.
 */
public interface ChessMessageHandler {

    /**
     * Indicates which routing keys this handler is interested in.
     *
     * @param routingKey The routing key from the chess game event
     * @return true if this handler wants to handle messages with this routing key
     */
    boolean canHandle(String routingKey);

    /**
     * Handles game.created event.
     *
     * @param message The chess game created message
     */
    default void handleGameCreated(ChessGameCreatedMessage message) {
        // Default: do nothing
    }

    /**
     * Handles game.ended event.
     *
     * @param message The chess game ended message
     */
    default void handleGameEnded(ChessGameEndedMessage message) {
        // Default: do nothing
    }

    /**
     * Handles move.made event.
     *
     * @param message The chess move made message
     */
    default void handleMoveMade(ChessMoveMadeMessage message) {
        // Default: do nothing
    }

    /**
     * Handles game.registered event.
     *
     * @param message The chess game registered message
     */
    default void handleGameRegistered(ChessGameRegisteredMessage message) {
        // Default: do nothing
    }

    /**
     * Handles achievement.acquired event.
     *
     * @param message The chess achievement acquired message
     */
    default void handleAchievementAcquired(ChessAchievementAcquiredMessage message) {
        // Default: do nothing
    }
}
