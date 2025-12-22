package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess;

import be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.dto.ChessAchievementAcquiredMessage;
import be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.dto.ChessGameCreatedMessage;
import be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.dto.ChessGameEndedMessage;
import be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.dto.ChessMoveMadeMessage;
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

    private static final String CLASS_NAME = ChessMessageTranslator.class.getSimpleName();

    @Value("${platform.chess.game-id}")
    private String platformGameId;

    /**
     * Translates game.created message to GAME_READY.
     * Chess game is ready to play when created.
     */
    public Optional<GameMessage> translateGameCreated(ChessGameCreatedMessage chess) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("chessGameId", chess.gameId());
            payload.put("matchId", chess.gameId());
            payload.put("whitePlayer", chess.whitePlayer());
            payload.put("blackPlayer", chess.blackPlayer());
            payload.put("fen", chess.currentFen());
            payload.put("status", chess.status());

            return Optional.of(GameMessage.builder()
                    .gameId(UUID.fromString(platformGameId))
                    .playerId(null)
                    .type(GameMessageType.GAME_READY)
                    .timestamp(parseTimestamp(chess.timestamp()))
                    .payload(payload)
                    .build());
        } catch (Exception e) {
            log.error("[{}] Failed to translate game.created message: {}", CLASS_NAME, e.getMessage(), e);
            return Optional.empty();
        }
    }

    /**
     * Translates game.ended message to GAME_ENDED.
     */
    public Optional<GameMessage> translateGameEnded(ChessGameEndedMessage chess) {
        try {
            UUID winnerId = extractWinnerId(chess);

            Map<String, Object> payload = new HashMap<>();
            payload.put("chessGameId", chess.gameId());
            payload.put("matchId", chess.gameId());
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
            log.error("[{}] Failed to translate game.ended message: {}", CLASS_NAME, e.getMessage(), e);
            return Optional.empty();
        }
    }

    /**
     * Translates move.made message to TELEMETRY_EVENT.
     */
    public Optional<GameMessage> translateMoveMade(ChessMoveMadeMessage chess) {
        try {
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
                    .playerId(null)
                    .type(GameMessageType.TELEMETRY_EVENT)
                    .timestamp(parseTimestamp(chess.timestamp()))
                    .payload(payload)
                    .build());
        } catch (Exception e) {
            log.error("[{}] Failed to translate move.made message: {}", CLASS_NAME, e.getMessage(), e);
            return Optional.empty();
        }
    }

    /**
     * Translates achievement.acquired message to ACHIEVEMENT_UNLOCKED.
     */
    public Optional<GameMessage> translateAchievementAcquired(ChessAchievementAcquiredMessage chess) {
        if (chess.playerId() == null || chess.playerId().isBlank()) {
            log.debug("[{}] Skipping achievement.acquired - no playerId", CLASS_NAME);
            return Optional.empty();
        }

        try {
            UUID playerId = UUID.fromString(chess.playerId());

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
            log.warn("[{}] Invalid playerId UUID in achievement.acquired: {}", CLASS_NAME, chess.playerId());
            return Optional.empty();
        } catch (Exception e) {
            log.error("[{}] Failed to translate achievement.acquired message: {}", CLASS_NAME, e.getMessage(), e);
            return Optional.empty();
        }
    }

    private String determineOutcome(String winner) {
        return switch (winner) {
            case "WHITE", "BLACK" -> "WIN";
            case "DRAW" -> "DRAW";
            default -> "UNKNOWN";
        };
    }

    private UUID extractWinnerId(ChessGameEndedMessage chess) {
        return null;
    }

    private Instant parseTimestamp(String timestamp) {
        String processedTimestamp = timestamp;

        if (!processedTimestamp.endsWith("Z")) {
            processedTimestamp = processedTimestamp + "Z";
        }

        if (processedTimestamp.contains(".")) {
            int dotIndex = processedTimestamp.indexOf('.');
            int endIndex = processedTimestamp.length();

            for (int i = dotIndex + 1; i < processedTimestamp.length(); i++) {
                if (!Character.isDigit(processedTimestamp.charAt(i))) {
                    endIndex = i;
                    break;
                }
            }

            int decimalPlaces = endIndex - dotIndex - 1;
            if (decimalPlaces > 6) {
                processedTimestamp = processedTimestamp.substring(0, dotIndex + 7)
                        + processedTimestamp.substring(endIndex);
            }
        }

        return Instant.parse(processedTimestamp);
    }
}
