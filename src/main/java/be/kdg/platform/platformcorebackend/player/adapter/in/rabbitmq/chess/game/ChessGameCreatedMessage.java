package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.game;

/**
 * Chess game created message.
 * Received when a new chess game is created.
 * Routing key: game.created
 */
public record ChessGameCreatedMessage(
        String gameId,
        String whitePlayer,
        String blackPlayer,
        String currentFen,
        String status,
        String messageType,
        String timestamp
) {
}
