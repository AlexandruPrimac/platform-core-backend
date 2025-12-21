package be.kdg.platform.platformcorebackend.player.adapter.out.lobby;

import be.kdg.platform.platformcorebackend.player.adapter.out.lobby.dto.LobbyEvent;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import org.springframework.stereotype.Component;

/**
 * Factory for creating {@link LobbyEvent} instances from domain aggregates.
 *
 * <p>
 * This factory centralizes the creation of lobby events to eliminate code duplication
 * across use cases and controllers. Events are sent via WebSocket to notify clients
 * of lobby state changes.
 * </p>
 */
@Component
public class LobbyEventFactory {

    /**
     * Creates a basic lobby event from a lobby aggregate.
     *
     * @param lobby the lobby aggregate containing current state
     * @return a new {@link LobbyEvent} with lobby state information
     */
    public LobbyEvent createEvent(Lobby lobby) {
        return new LobbyEvent(
                lobby.getId().id().toString(),
                null,
                lobby.getStatus(),
                lobby.getMode(),
                lobby.getAidifficulty(),
                lobby.getOwnerPlayerId().id(),
                lobby.getOpponentPlayerId() != null ? lobby.getOpponentPlayerId().id() : null,
                null,
                null
        );
    }
}
