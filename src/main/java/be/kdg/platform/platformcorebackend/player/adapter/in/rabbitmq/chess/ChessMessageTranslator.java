package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessage;
import be.kdg.platform.platformcorebackend.player.domain.enums.GameMessageType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Translates chess game messages into platform's internal GameMessage format.
 * This is the core of the Anti-Corruption Layer (ACL) for chess game integration.
 */
@Slf4j
@Component
public class ChessMessageTranslator {

    @Value("${platform.chess.game-id}")
    private String platformGameId;

    /**
     * Translates game.created message to GAME_READY.
     * Chess game is ready to play when created.
     */
    public Optional<GameMessage> translateGameCreated(ChessGameCreatedMessage chess) {
        try {
            return Optional.of(GameMessage.builder()
                    .gameId(UUID.fromString(platformGameId))
                    .playerId(null) // System event, no specific player
                    .type(GameMessageType.GAME_READY)
                    .timestamp(Instant.parse(chess.timestamp()))
                    .payload(Map.of(
                            "chessGameId", chess.gameId(),
                            "whitePlayer", chess.whitePlayer(),
                            "blackPlayer", chess.blackPlayer(),
                            "fen", chess.currentFen(),
                            "status", chess.status()
                    ))
                    .build());
        } catch (Exception e) {
            log.error("Failed to translate game.created message: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    /**
     * Translates game.ended message to GAME_ENDED.
     */
    public Optional<GameMessage> translateGameEnded(ChessGameEndedMessage chess) {
        try {
            UUID winnerId = extractWinnerId(chess);

            return Optional.of(GameMessage.builder()
                    .gameId(UUID.fromString(platformGameId))
                    .playerId(winnerId)
                    .type(GameMessageType.GAME_ENDED)
                    .timestamp(Instant.parse(chess.timestamp()))
                    .payload(Map.of(
                            "chessGameId", chess.gameId(),
                            "outcome", determineOutcome(chess.winner()),
                            "winner", chess.winner(),
                            "endReason", chess.endReason(),
                            "totalMoves", chess.totalMoves(),
                            "finalFen", chess.finalFen(),
                            "whitePlayer", chess.whitePlayer(),
                            "blackPlayer", chess.blackPlayer()
                    ))
                    .build());
        } catch (Exception e) {
            log.error("Failed to translate game.ended message: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    /**
     * Translates move.made message to TELEMETRY_EVENT.
     * Moves are telemetry for the platform.
     */
    public Optional<GameMessage> translateMoveMade(ChessMoveMadeMessage chess) {
        try {
            return Optional.of(GameMessage.builder()
                    .gameId(UUID.fromString(platformGameId))
                    .playerId(null) // Player UUID not available in move message
                    .type(GameMessageType.TELEMETRY_EVENT)
                    .timestamp(Instant.parse(chess.timestamp()))
                    .payload(Map.of(
                            "chessGameId", chess.gameId(),
                            "from", chess.fromSquare(),
                            "to", chess.toSquare(),
                            "san", chess.sanNotation(),
                            "player", chess.player(),
                            "moveNumber", chess.moveNumber(),
                            "fen", chess.fenAfterMove(),
                            "whitePlayer", chess.whitePlayer(),
                            "blackPlayer", chess.blackPlayer()
                    ))
                    .build());
        } catch (Exception e) {
            log.error("Failed to translate move.made message: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    /**
     * Translates achievement.acquired message to ACHIEVEMENT_UNLOCKED.
     * Only translates if playerId is present and valid UUID.
     */
    public Optional<GameMessage> translateAchievementAcquired(ChessAchievementAcquiredMessage chess) {
        // Only translate if playerId is present and valid UUID
        if (chess.playerId() == null || chess.playerId().isBlank()) {
            log.debug("Skipping achievement.acquired - no playerId");
            return Optional.empty();
        }

        try {
            UUID playerId = UUID.fromString(chess.playerId());

            return Optional.of(GameMessage.builder()
                    .gameId(UUID.fromString(platformGameId))
                    .playerId(playerId)
                    .type(GameMessageType.ACHIEVEMENT_UNLOCKED)
                    .timestamp(Instant.parse(chess.timestamp()))
                    .payload(Map.of(
                            "chessGameId", chess.gameId(),
                            "achievementId", chess.achievementType(),
                            "achievementName", chess.achievementDescription(),
                            "playerId", chess.playerId(),
                            "playerName", chess.playerName()
                    ))
                    .build());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid playerId UUID in achievement.acquired: {}", chess.playerId());
            return Optional.empty();
        } catch (Exception e) {
            log.error("Failed to translate achievement.acquired message: {}", e.getMessage(), e);
            return Optional.empty();
        }
    }

    /**
     * Determines the outcome for the platform based on chess winner.
     */
    private String determineOutcome(String winner) {
        return switch (winner) {
            case "WHITE", "BLACK" -> "WIN";
            case "DRAW" -> "DRAW";
            default -> "UNKNOWN";
        };
    }

    /**
     * Extracts winner player ID from chess message.
     * For V1, returns null since chess doesn't include platform player UUIDs.
     */
    private UUID extractWinnerId(ChessGameEndedMessage chess) {
        // Future enhancement: Map chess player names to platform UUIDs
        return null;
    }
}
