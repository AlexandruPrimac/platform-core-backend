package be.kdg.platform.platformcorebackend.player.adapter.out.lobby;

import be.kdg.platform.platformcorebackend.player.adapter.out.lobby.dto.LobbyEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes {@link LobbyEvent} instances over WebSockets to all clients
 * that are subscribed to a specific lobby topic.
 *
 * <p>
 * This output adapter is responsible for broadcasting lobby state changes
 * to all connected WebSocket clients. It uses Spring's STOMP messaging
 * infrastructure to push real-time updates.
 * </p>
 *
 * <p>
 * Topic pattern: <code>/topic/lobbies/{lobbyId}</code>
 * </p>
 *
 * <p>
 * Clients must subscribe to the appropriate topic to receive updates:
 * </p>
 * <pre>{@code
 * stompClient.subscribe('/topic/lobbies/123e4567-e89b-12d3-a456-426614174000', callback);
 * }</pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LobbySocketPublisher {

    private static final String CLASS_NAME = LobbySocketPublisher.class.getSimpleName();
    private static final String LOBBY_TOPIC_PREFIX = "/topic/lobbies/";

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Publishes the given lobby event to all clients subscribed to the lobby topic.
     *
     * <p>
     * The event is serialized to JSON and broadcast to the destination
     * <code>/topic/lobbies/{lobbyId}</code>, where all subscribed clients
     * will receive the update.
     * </p>
     *
     * @param event the event to publish, containing lobby state information
     */
    public void publish(LobbyEvent event) {
        String destination = LOBBY_TOPIC_PREFIX + event.lobbyId();

        log.debug("[{}] Publishing lobby event to {}: {}", CLASS_NAME, destination, event);
        messagingTemplate.convertAndSend(destination, event);
    }
}