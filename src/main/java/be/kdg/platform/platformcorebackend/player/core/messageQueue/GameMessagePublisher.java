package be.kdg.platform.platformcorebackend.player.core.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameMessage;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service for publishing game messages to RabbitMQ queues.
 * <p>
 * Routes messages to game-specific queues using the outbound channel
 * configuration from the game catalog.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GameMessagePublisher {

    private static final String CLASS_NAME = GameMessagePublisher.class.getSimpleName();

    /**
     * Templates
     */
    private final RabbitTemplate rabbitTemplate;

    /**
     * Ports
     */
    private final LoadGameCatalogPort loadGameCatalogPort;

    /**
     * Send a message from the platform to a specific game.
     * Uses the outboundChannel from GameCatalogEntry.
     */
    public void sendToGame(UUID gameId, GameMessage message) {
        GameId id = new GameId(gameId);
        GameCatalogEntry catalog = loadGameCatalogPort.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No game catalog entry found for gameId=" + gameId));

        String outboundQueue = catalog.outboundChannel();

        log.info("[{}] Sending GameMessage to game {} via queue '{}', type={}",
                CLASS_NAME, gameId, outboundQueue, message.getType());

        rabbitTemplate.convertAndSend(outboundQueue, message);
    }
}


/** Example usage
 *  gameMessagePublisher.sendToGame(
 *         gameId,
 *         GameMessage.builder()
 *                 .gameId(gameId)
 *                 .playerId(playerId)
 *                 .type(GameMessageType.GAME_STARTED)
 *                 .timestamp(Instant.now())
 *                 .payload(Map.of("lobbyId", lobbyId))
 *                 .build()
 * );
 */