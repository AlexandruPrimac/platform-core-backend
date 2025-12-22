package be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess;

import be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.dto.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * Main Anti-Corruption Layer (ACL) listener for the external chess game.
 * Receives all chess game events and delegates to registered handlers based on their interests.
 */
@Slf4j
@Component
public class ChessGameAclListener {

    private static final String CLASS_NAME = ChessGameAclListener.class.getSimpleName();

    private final List<ChessMessageHandler> handlers;
    private final ObjectMapper objectMapper;

    public ChessGameAclListener(List<ChessMessageHandler> handlers, ObjectMapper objectMapper) {
        this.handlers = handlers;
        this.objectMapper = objectMapper;
        log.info("[{}] Initialized with {} handlers", CLASS_NAME, handlers.size());
    }

    /**
     * Listens to chess game events and routes them to appropriate handlers.
     */
    @RabbitListener(
            queues = "${platform.messaging.chess.inbound-queue}",
            containerFactory = "chessRabbitListenerContainerFactory"
    )
    public void handleChessGameEvent(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        log.info("[{}] Received chess game event with routing key={}", CLASS_NAME, routingKey);

        try {
            switch (routingKey) {
                case "game.created" -> handleGameCreated(message, routingKey);
                case "game.ended" -> handleGameEnded(message, routingKey);
                case "move.made" -> handleMoveMade(message, routingKey);
                case "game.registered" -> handleGameRegistered(message, routingKey);
                case "achievement.acquired" -> handleAchievementAcquired(message, routingKey);
                default -> log.warn("[{}] Unknown routing key from chess game: {}", CLASS_NAME, routingKey);
            }
        } catch (Exception e) {
            log.error("[{}] Error processing chess event: routingKey={}, error={}",
                    CLASS_NAME, routingKey, e.getMessage(), e);
        }
    }

    private void handleGameCreated(Message message, String routingKey) throws IOException {
        ChessGameCreatedMessage chessMessage = deserialize(message, ChessGameCreatedMessage.class);

        handlers.stream()
                .filter(handler -> handler.canHandle(routingKey))
                .forEach(handler -> {
                    try {
                        handler.handleGameCreated(chessMessage);
                    } catch (Exception e) {
                        log.error("[{}] Handler {} failed to process game.created: {}",
                                CLASS_NAME, handler.getClass().getSimpleName(), e.getMessage(), e);
                    }
                });
    }

    private void handleGameEnded(Message message, String routingKey) throws IOException {
        ChessGameEndedMessage chessMessage = deserialize(message, ChessGameEndedMessage.class);

        handlers.stream()
                .filter(handler -> handler.canHandle(routingKey))
                .forEach(handler -> {
                    try {
                        handler.handleGameEnded(chessMessage);
                    } catch (Exception e) {
                        log.error("[{}] Handler {} failed to process game.ended: {}",
                                CLASS_NAME, handler.getClass().getSimpleName(), e.getMessage(), e);
                    }
                });
    }

    private void handleMoveMade(Message message, String routingKey) throws IOException {
        ChessMoveMadeMessage chessMessage = deserialize(message, ChessMoveMadeMessage.class);

        handlers.stream()
                .filter(handler -> handler.canHandle(routingKey))
                .forEach(handler -> {
                    try {
                        handler.handleMoveMade(chessMessage);
                    } catch (Exception e) {
                        log.error("[{}] Handler {} failed to process move.made: {}",
                                CLASS_NAME, handler.getClass().getSimpleName(), e.getMessage(), e);
                    }
                });
    }

    private void handleGameRegistered(Message message, String routingKey) throws IOException {
        ChessGameRegisteredMessage chessMessage = deserialize(message, ChessGameRegisteredMessage.class);

        handlers.stream()
                .filter(handler -> handler.canHandle(routingKey))
                .forEach(handler -> {
                    try {
                        handler.handleGameRegistered(chessMessage);
                    } catch (Exception e) {
                        log.error("[{}] Handler {} failed to process game.registered: {}",
                                CLASS_NAME, handler.getClass().getSimpleName(), e.getMessage(), e);
                    }
                });
    }

    private void handleAchievementAcquired(Message message, String routingKey) throws IOException {
        ChessAchievementAcquiredMessage chessMessage = deserialize(message, ChessAchievementAcquiredMessage.class);

        handlers.stream()
                .filter(handler -> handler.canHandle(routingKey))
                .forEach(handler -> {
                    try {
                        handler.handleAchievementAcquired(chessMessage);
                    } catch (Exception e) {
                        log.error("[{}] Handler {} failed to process achievement.acquired: {}",
                                CLASS_NAME, handler.getClass().getSimpleName(), e.getMessage(), e);
                    }
                });
    }

    private <T> T deserialize(Message message, Class<T> type) throws IOException {
        return objectMapper.readValue(message.getBody(), type);
    }
}
