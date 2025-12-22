package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.game;

/**
 * Chess game ended message.
 * Received when a chess game ends (checkmate or draw).
 * Routing key: game.ended
 */
public record ChessGameEndedMessage(
        String gameId,
        String whitePlayer,
        String blackPlayer,
        String finalFen,
        String endReason,  // CHECKMATE | DRAW
        String winner,     // WHITE | BLACK | DRAW
        Integer totalMoves,
        String messageType,
        String timestamp
) {
}
