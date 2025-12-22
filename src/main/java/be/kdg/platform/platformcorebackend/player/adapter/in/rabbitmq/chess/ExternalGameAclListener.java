package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess;

import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.game.GameEventListener;
import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.achievement.ChessAchievementAcquiredMessage;
import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.achievement.ChessAchievementSyncService;
import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.game.ChessGameCreatedMessage;
import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.game.ChessGameEndedMessage;
import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.game.ChessGameRegisteredMessage;
import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.game.ChessMoveMadeMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Anti-Corruption Layer (ACL) for integrating the external chess game.
 * Translates chess-specific message formats into platform's internal GameMessage format.
 * <p>
 * Routing Keys Handled:
 * - game.created: Chess game created → GAME_READY
 * - game.ended: Chess game ended → GAME_ENDED
 * - move.made: Chess move made → TELEMETRY_EVENT
 * - game.registered: Chess registered → Auto-sync achievements
 * - achievement.acquired: Chess achievement → ACHIEVEMENT_UNLOCKED
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExternalGameAclListener {

    private final ChessMessageTranslator translator;
    private final GameEventListener gameEventListener;
    private final ChessAchievementSyncService achievementSyncService;
    private final ObjectMapper objectMapper;

    /**
     * Listens to chess game events and routes them based on routing key.
     * Uses the chess virtual host connection factory.
     */
    @RabbitListener(
            queues = "${platform.messaging.chess.inbound-queue}",
            containerFactory = "chessRabbitListenerContainerFactory"
    )
    public void handleChessGameEvent(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        log.info("Received chess game event with routing key: {}", routingKey);

        try {
            switch (routingKey) {
                case "game.created" -> handleGameCreated(message);
                case "game.ended" -> handleGameEnded(message);
                case "move.made" -> handleMoveMade(message);
                case "game.registered" -> handleGameRegistered(message);
                case "achievement.acquired" -> handleAchievementAcquired(message);
                default -> log.warn("Unknown routing key from chess game: {}", routingKey);
            }
        } catch (Exception e) {
            log.error("Error processing chess event: routing_key={}, error={}",
                    routingKey, e.getMessage(), e);
        }
    }

    /**
     * Handles game.created routing key.
     * Translates to GAME_READY and forwards to internal systems.
     */
    private void handleGameCreated(Message message) throws IOException {
        ChessGameCreatedMessage chess = deserialize(message, ChessGameCreatedMessage.class);

        translator.translateGameCreated(chess).ifPresentOrElse(
                platformMessage -> {
                    log.info("Translated game.created to GAME_READY for chessGameId={}", chess.gameId());
                    gameEventListener.handleGameEvent(platformMessage);
                },
                () -> log.warn("Failed to translate game.created message")
        );
    }

    /**
     * Handles game.ended routing key.
     * Translates to GAME_ENDED and forwards to internal systems.
     */
    private void handleGameEnded(Message message) throws IOException {
        ChessGameEndedMessage chess = deserialize(message, ChessGameEndedMessage.class);

        translator.translateGameEnded(chess).ifPresentOrElse(
                platformMessage -> {
                    log.info("Translated game.ended to GAME_ENDED for chessGameId={}, winner={}",
                            chess.gameId(), chess.winner());
                    gameEventListener.handleGameEvent(platformMessage);
                },
                () -> log.warn("Failed to translate game.ended message")
        );
    }

    /**
     * Handles move.made routing key.
     * Translates to TELEMETRY_EVENT and forwards to internal systems.
     */
    private void handleMoveMade(Message message) throws IOException {
        ChessMoveMadeMessage chess = deserialize(message, ChessMoveMadeMessage.class);

        translator.translateMoveMade(chess).ifPresentOrElse(
                platformMessage -> {
                    log.debug("Translated move.made to TELEMETRY_EVENT for chessGameId={}, move={}",
                            chess.gameId(), chess.sanNotation());
                    gameEventListener.handleGameEvent(platformMessage);
                },
                () -> log.warn("Failed to translate move.made message")
        );
    }

    /**
     * Handles game.registered routing key.
     * Auto-syncs achievements to platform catalog.
     */
    private void handleGameRegistered(Message message) throws IOException {
        ChessGameRegisteredMessage chess = deserialize(message, ChessGameRegisteredMessage.class);

        log.info("Processing game.registered - syncing {} achievements",
                chess.availableAchievements().size());
        achievementSyncService.syncAchievements(chess);
    }

    /**
     * Handles achievement.acquired routing key.
     * Translates to ACHIEVEMENT_UNLOCKED and forwards to internal systems.
     */
    private void handleAchievementAcquired(Message message) throws IOException {
        ChessAchievementAcquiredMessage chess = deserialize(message, ChessAchievementAcquiredMessage.class);

        translator.translateAchievementAcquired(chess).ifPresentOrElse(
                platformMessage -> {
                    log.info("Translated achievement.acquired to ACHIEVEMENT_UNLOCKED: achievement={}, player={}",
                            chess.achievementType(), chess.playerName());
                    gameEventListener.handleGameEvent(platformMessage);
                },
                () -> log.debug("Skipped achievement.acquired message (missing/invalid playerId)")
        );
    }

    /**
     * Deserializes RabbitMQ message body to specified type.
     */
    private <T> T deserialize(Message message, Class<T> type) throws IOException {
        byte[] body = message.getBody();
        return objectMapper.readValue(body, type);
    }
}