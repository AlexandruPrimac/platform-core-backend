package be.kdg.platform.platformcorebackend.player.core.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessage;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessageQueueConfiguration;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.port.out.messageQueue.LoadGameMessageQueueConfigurationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameMessagePublisher {

    private final RabbitTemplate rabbitTemplate;
    private final LoadGameMessageQueueConfigurationPort loadConfigPort;

    /**
     * Send a message from the platform to a specific game.
     * Uses the outboundChannel from GameMessageQueueConfiguration.
     */
    public void sendToGame(UUID gameId, GameMessage message) {
        GameId id = new GameId(gameId);
        GameMessageQueueConfiguration config = loadConfigPort.findByGameId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No message queue configuration found for gameId=" + gameId));

        String outboundQueue = config.getOutboundChannel();

        log.info("Sending GameMessage to game {} via queue '{}', type={}",
                gameId, outboundQueue, message.getType());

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