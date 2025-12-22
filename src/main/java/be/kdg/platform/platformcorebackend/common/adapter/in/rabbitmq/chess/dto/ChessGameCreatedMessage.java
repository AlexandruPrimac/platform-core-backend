package be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.dto;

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
