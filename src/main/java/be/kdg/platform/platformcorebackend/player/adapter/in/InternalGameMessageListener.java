package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessage;
import be.kdg.platform.platformcorebackend.player.domain.enums.GameMessageType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InternalGameMessageListener {

    // Inject services here that need to react to game events, e.g.:
    // private final TelemetryService telemetryService;
    // private final AchievementService achievementService;
    // private final LobbyService lobbyService;

    /**
     * Listens to messages from internal game instances.
     * Uses the default virtual host (/) connection factory.
     */
    @RabbitListener(
            queues = "${platform.messaging.internal-game.inbound-queue}",
            containerFactory = "defaultRabbitListenerContainerFactory"
    )
    public void handleGameMessage(GameMessage message) {
        log.info("Received GameMessage from internal game: gameId={}, type={}",
                message.getGameId(), message.getType());

        // Example dispatch based on type
        if (message.getType() == GameMessageType.MOVE_PLAYED) {
            handleMovePlayed(message);
        } else if (message.getType() == GameMessageType.GAME_ENDED) {
            handleGameEnded(message);
        } else if (message.getType() == GameMessageType.TELEMETRY_EVENT) {
            handleTelemetry(message);
        } else {
            log.warn("Unhandled GameMessageType: {}", message.getType());
        }
    }

    private void handleMovePlayed(GameMessage message) {
        // TODO: integrate with telemetry logging, gamestate, etc.
        log.debug("Handling MOVE_PLAYED: {}", message);
    }

    private void handleGameEnded(GameMessage message) {
        // TODO: achievements, stats updates, etc.
        log.debug("Handling GAME_ENDED: {}", message);
    }

    private void handleTelemetry(GameMessage message) {
        // TODO: send to your gameplay logging module
        log.debug("Handling TELEMETRY_EVENT: {}", message);
    }
}