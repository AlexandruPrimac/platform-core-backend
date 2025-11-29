package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessage;
import be.kdg.platform.platformcorebackend.player.domain.enums.GameMessageType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/**
 * Anti-Corruption Layer (ACL) for integrating the external game.
 * Translates the external game's event format into internal GameMessage events.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExternalGameAclListener {

    // Inject internal services / publishers, e.g.:
    // private final GameMessagePublisher internalPublisher;
    // private final TelemetryService telemetryService;

    /**
     * For now, assume the external game also sends JSON that can be mapped to a GameMessage-like DTO.
     * If the format is different, create a separate ExternalGameEvent DTO and map it manually here.
     */
    @RabbitListener(queues = "${platform.messaging.external-game.inbound-queue}")
    public void handleExternalGameEvent(Map<String, Object> externalPayload) {
        log.info("Received event from EXTERNAL game: {}", externalPayload);

        // TODO: adapt this based on the actual external game event structure
        // Example mapping:
        UUID gameId = UUID.fromString((String) externalPayload.get("gameId"));
        UUID playerId = externalPayload.get("playerId") != null
                ? UUID.fromString((String) externalPayload.get("playerId"))
                : null;

        GameMessageType type = GameMessageType.valueOf((String) externalPayload.get("type"));

        GameMessage internalMessage = GameMessage.builder()
                .gameId(gameId)
                .playerId(playerId)
                .type(type)
                .payload(externalPayload)
                .build();

        // Now forward to internal systems (logging, stats, etc.)
        dispatchToInternalSystems(internalMessage);
    }

    private void dispatchToInternalSystems(GameMessage internalMessage) {
        // TODO: integrate with your telemetry, achievements, etc.
        log.debug("Dispatching translated external event as internal GameMessage: {}", internalMessage);
    }
}