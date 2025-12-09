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

    public static final String CLASS_NAME = LobbyEventFactory.class.getName();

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

    /**
     * Creates a lobby event with game match ID.
     *
     * @param lobby   the lobby aggregate containing current state
     * @param matchId the game match ID to include in the event
     * @return a new {@link LobbyEvent} with lobby state and match ID
     */
    public LobbyEvent createEventWithMatchId(Lobby lobby, String matchId) {
        return new LobbyEvent(
                lobby.getId().id().toString(),
                matchId,
                lobby.getStatus(),
                lobby.getMode(),
                lobby.getAidifficulty(),
                lobby.getOwnerPlayerId().id(),
                lobby.getOpponentPlayerId() != null ? lobby.getOpponentPlayerId().id() : null,
                null,
                null
        );
    }

    /**
     * Creates a lobby event with redirect URLs for players.
     * Used when a game session starts and players need to be redirected to the game.
     *
     * @param lobby                 the lobby aggregate containing current state
     * @param matchId               the game match ID
     * @param redirectUrlForOwner   the redirect URL for the lobby owner
     * @param redirectUrlForOpponent the redirect URL for the opponent
     * @return a new {@link LobbyEvent} with lobby state, match ID, and redirect URLs
     */
    public LobbyEvent createEventWithRedirects(
            Lobby lobby,
            String matchId,
            String redirectUrlForOwner,
            String redirectUrlForOpponent
    ) {
        return new LobbyEvent(
                lobby.getId().id().toString(),
                matchId,
                lobby.getStatus(),
                lobby.getMode(),
                lobby.getAidifficulty(),
                lobby.getOwnerPlayerId().id(),
                lobby.getOpponentPlayerId() != null ? lobby.getOpponentPlayerId().id() : null,
                redirectUrlForOwner,
                redirectUrlForOpponent
        );
    }
}
