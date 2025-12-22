package be.kdg.platform.platformcorebackend.player.adapter.in.websocket;

import be.kdg.platform.platformcorebackend.player.domain.enums.AIDifficulty;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyMode;

/**
 * Represents messages sent from the frontend to the lobby WebSocket endpoint.
 *
 * <p>
 * This DTO is used to deserialize incoming STOMP messages from clients
 * connecting to the lobby WebSocket channel. It encapsulates the command
 * type and associated payload data.
 * </p>
 *
 * <p>
 * The JSON shape matches the TypeScript type definition on the frontend:
 * </p>
 *
 * <pre>{@code
 * interface LobbyClientMessage {
 *   type: "JOIN_LOBBY" | "SET_MODE" | "SET_AI_DIFFICULTY" | "START_GAME";
 *   payload: {
 *     lobbyId: string;
 *     mode?: "UNDECIDED" | "AI" | "MULTIPLAYER";
 *     aiDifficulty?: "NON" | "EASY" | "MEDIUM" | "HARD" | "VERY_HARD";
 *   };
 * }
 * }</pre>
 *
 * @param type the command type identifying the action to perform
 * @param payload the data associated with the command
 */
public record LobbyClientMessage(
        String type,
        Payload payload
) {
    /**
     * Represents the payload data for a lobby WebSocket message.
     *
     * @param lobbyId the unique identifier of the lobby (may be redundant with path variable)
     * @param mode the lobby mode to set (only applicable for SET_MODE command type)
     * @param aiDifficulty the AI difficulty level to set (only applicable for SET_AI_DIFFICULTY command type)
     */
    public record Payload(
            String lobbyId,
            LobbyMode mode,
            AIDifficulty aiDifficulty
    ) {}
}