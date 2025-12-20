package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess;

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
        String player,         // WHITE | BLACK
        Integer moveNumber,
        String whitePlayer,
        String blackPlayer,
        String moveTime,
        String messageType,
        String timestamp
) {
}
