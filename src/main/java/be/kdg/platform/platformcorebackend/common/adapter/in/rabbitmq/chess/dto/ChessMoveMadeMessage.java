package be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.dto;

/**
 * Chess move made message.
 * Received when a player makes a move in a chess game.
 * Routing key: move.made
 */
public record ChessMoveMadeMessage(
        String gameId,
        String fromSquare,
        String toSquare,
        String sanNotation,
        String fenAfterMove,
        String player,
        Integer moveNumber,
        String whitePlayer,
        String blackPlayer,
        String moveTime,
        String messageType,
        String timestamp
) {
}
