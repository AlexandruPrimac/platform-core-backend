package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess;

import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.achievement.ChessAchievementAcquiredMessage;
import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.game.ChessGameCreatedMessage;
import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.game.ChessGameEndedMessage;
import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.game.ChessMoveMadeMessage;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameMessage;
import be.kdg.platform.platformcorebackend.player.domain.enums.GameMessageType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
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
            // Use HashMap to allow null values
            Map<String, Object> payload = new HashMap<>();
            payload.put("chessGameId", chess.gameId());
            payload.put("matchId", chess.gameId()); // Chess gameId is actually the platform matchId
            payload.put("whitePlayer", chess.whitePlayer());
            payload.put("blackPlayer", chess.blackPlayer());
            payload.put("fen", chess.currentFen());
            payload.put("status", chess.status());

            return Optional.of(GameMessage.builder()
                    .gameId(UUID.fromString(platformGameId))
                    .playerId(null) // System event, no specific player
                    .type(GameMessageType.GAME_READY)
                    .timestamp(parseTimestamp(chess.timestamp()))
                    .payload(payload)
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

            // Use HashMap to allow null values (Map.of() doesn't allow nulls)
            Map<String, Object> payload = new HashMap<>();
            payload.put("chessGameId", chess.gameId());
            payload.put("matchId", chess.gameId()); // Chess gameId is actually the platform matchId
            payload.put("outcome", determineOutcome(chess.winner()));
            payload.put("winner", chess.winner());
            payload.put("endReason", chess.endReason());
            payload.put("totalMoves", chess.totalMoves());
            payload.put("finalFen", chess.finalFen());
            payload.put("whitePlayer", chess.whitePlayer());
            payload.put("blackPlayer", chess.blackPlayer());

            return Optional.of(GameMessage.builder()
                    .gameId(UUID.fromString(platformGameId))
                    .playerId(winnerId)
                    .type(GameMessageType.GAME_ENDED)
                    .timestamp(parseTimestamp(chess.timestamp()))
                    .payload(payload)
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
            // Use HashMap to allow null values
            Map<String, Object> payload = new HashMap<>();
            payload.put("chessGameId", chess.gameId());
            payload.put("from", chess.fromSquare());
            payload.put("to", chess.toSquare());
            payload.put("san", chess.sanNotation());
            payload.put("player", chess.player());
            payload.put("moveNumber", chess.moveNumber());
            payload.put("fen", chess.fenAfterMove());
            payload.put("whitePlayer", chess.whitePlayer());
            payload.put("blackPlayer", chess.blackPlayer());

            return Optional.of(GameMessage.builder()
                    .gameId(UUID.fromString(platformGameId))
                    .playerId(null) // Player UUID not available in move message
                    .type(GameMessageType.TELEMETRY_EVENT)
                    .timestamp(parseTimestamp(chess.timestamp()))
                    .payload(payload)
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

            // Use HashMap to allow null values
            Map<String, Object> payload = new HashMap<>();
            payload.put("chessGameId", chess.gameId());
            payload.put("achievementId", chess.achievementType());
            payload.put("achievementName", chess.achievementDescription());
            payload.put("playerId", chess.playerId());
            payload.put("playerName", chess.playerName());

            return Optional.of(GameMessage.builder()
                    .gameId(UUID.fromString(platformGameId))
                    .playerId(playerId)
                    .type(GameMessageType.ACHIEVEMENT_UNLOCKED)
                    .timestamp(parseTimestamp(chess.timestamp()))
                    .payload(payload)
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

    /**
     * Parses timestamp with nanosecond precision.
     * Chess game sends timestamps with up to 9 decimal places (nanoseconds),
     * but Java's Instant.parse() only supports up to 6 (microseconds).
     * Also handles missing 'Z' timezone indicator.
     */
    private Instant parseTimestamp(String timestamp) {
        String processedTimestamp = timestamp;

        // Ensure timestamp ends with 'Z' for UTC
        if (!processedTimestamp.endsWith("Z")) {
            processedTimestamp = processedTimestamp + "Z";
        }

        // If timestamp has more than 6 decimal places, truncate to 6
        if (processedTimestamp.contains(".")) {
            int dotIndex = processedTimestamp.indexOf('.');
            int endIndex = processedTimestamp.length();

            // Find the end of decimal digits (before 'Z' or other non-digit)
            for (int i = dotIndex + 1; i < processedTimestamp.length(); i++) {
                if (!Character.isDigit(processedTimestamp.charAt(i))) {
                    endIndex = i;
                    break;
                }
            }

            int decimalPlaces = endIndex - dotIndex - 1;
            if (decimalPlaces > 6) {
                // Truncate to 6 decimal places
                processedTimestamp = processedTimestamp.substring(0, dotIndex + 7) +
                        processedTimestamp.substring(endIndex);
            }
        }

        return Instant.parse(processedTimestamp);
    }
}
