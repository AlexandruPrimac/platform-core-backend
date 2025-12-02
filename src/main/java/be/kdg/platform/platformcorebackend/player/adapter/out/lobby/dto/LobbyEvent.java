package be.kdg.platform.platformcorebackend.player.adapter.out.lobby.dto;

import be.kdg.platform.platformcorebackend.player.domain.enums.AIDifficulty;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyStatus;

import java.util.UUID;

/**
 * Represents an event that describes a state change or action within a lobby.
 *
 * <p>
 * Instances of this record are sent over WebSocket to all subscribed clients,
 * allowing UIs to update in real time (e.g. player joined, game started).
 * </p>
 */
public record LobbyEvent(
        String lobbyId,
        String matchId,
        LobbyStatus status,
        LobbyMode lobbyMode,
        AIDifficulty aiDifficulty,
        UUID ownerPlayerId,
        UUID opponentPlayerId,
        String redirectUrlForOwner,
        String redirectUrlForOpponent
) {
}