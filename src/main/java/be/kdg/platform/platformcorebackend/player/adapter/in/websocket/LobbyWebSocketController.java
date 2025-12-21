package be.kdg.platform.platformcorebackend.player.adapter.in.websocket;

import be.kdg.platform.platformcorebackend.player.adapter.out.lobby.LobbySocketPublisher;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;
import be.kdg.platform.platformcorebackend.player.adapter.out.lobby.dto.LobbyEvent;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionMode;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.CreateGameSessionResult;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.CreateGameSessionCommand;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.CreateGameSessionUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.ChooseAIDifficultyUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.ChooseLobbyModeUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.GetLobbyUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.JoinLobbyUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

/**
 * Handles inbound WebSocket commands for lobbies.
 *
 * <p>
 * This controller serves as the entry point for all lobby-related WebSocket
 * communications using the STOMP protocol. It receives commands from clients
 * and delegates business logic to appropriate use cases.
 * </p>
 *
 * <p>
 * STOMP destination (client → server):
 * <ul>
 *     <li><code>/app/lobbies/{lobbyId}</code></li>
 * </ul>
 *
 * This matches WebSocketConfig's typical configuration:
 * <ul>
 *     <li>application destination prefix: <code>/app</code></li>
 *     <li>simple broker prefix: <code>/topic</code></li>
 * </ul>
 * </p>
 *
 * <p>
 * Outbound events are published via {@link LobbySocketPublisher}
 * to <code>/topic/lobbies/{lobbyId}</code>, which clients
 * subscribe to for real-time updates.
 * </p>
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class LobbyWebSocketController {

    private static final String CLASS_NAME = LobbyWebSocketController.class.getSimpleName();

    private final ChooseLobbyModeUseCase chooseLobbyModeUseCase;
    private final ChooseAIDifficultyUseCase chooseAIDifficultyUseCase;
    private final JoinLobbyUseCase joinLobbyUseCase;
    private final LobbySocketPublisher lobbySocketPublisher;
    private final GetLobbyUseCase getLobbyUseCase;
    private final CreateGameSessionUseCase createGameSessionUseCase;

    /**
     * Entry-point for all lobby-related WebSocket commands.
     *
     * <p>
     * Processes incoming STOMP messages and routes them to appropriate
     * handler methods based on the message type. Supported message types:
     * <ul>
     *     <li>JOIN_LOBBY - Player joins an existing lobby</li>
     *     <li>SET_MODE - Lobby owner changes the game mode</li>
     *     <li>SET_AI_DIFFICULTY - Lobby owner sets the AI difficulty level</li>
     *     <li>START_GAME - Initiates game session creation</li>
     * </ul>
     * </p>
     *
     * @param lobbyId the lobby ID extracted from the STOMP destination path
     * @param message the message payload sent by the client containing type and payload
     * @param principal the authenticated player's principal, resolved via {@link be.kdg.platform.platformcorebackend.common.websocket.JwtStompChannelInterceptor}
     */
    @MessageMapping("/lobbies/{lobbyId}")
    public void handleLobbyCommand(
            @DestinationVariable String lobbyId,
            LobbyClientMessage message,
            Principal principal
    ) {
        if (principal == null) {
            log.warn("[{}] Missing Principal on WebSocket message. Ignoring.", CLASS_NAME);
            return;
        }

        PlayerId playerId = PlayerId.from(principal.getName());
        LobbyId lid = LobbyId.from(lobbyId);

        String type = message.type();
        log.debug("[{}] Received WS command '{}' for lobby {} from player {}",
                CLASS_NAME, type, lid.id(), playerId.id());

        switch (type) {
            case "JOIN_LOBBY" -> handleJoinLobby(lid, playerId);
            case "SET_MODE" -> handleSetMode(lid, playerId, message);
            case "SET_AI_DIFFICULTY" -> handleSetAIDifficulty(lid, playerId, message);
            case "START_GAME" -> handleStartGame(lid, playerId);
            default -> log.warn("[{}] Unknown lobby WS command type '{}'", CLASS_NAME, type);
        }
    }

    /**
     * Handles "JOIN_LOBBY" messages sent when a player connects to a lobby they don't own.
     *
     * <p>
     * This method invokes the {@link JoinLobbyUseCase} to add the player to the lobby,
     * then publishes a {@link LobbyEvent} to notify all subscribed clients of the
     * lobby state change.
     * </p>
     *
     * @param lobbyId the unique identifier of the lobby to join
     * @param playerId the unique identifier of the player attempting to join
     */
    private void handleJoinLobby(LobbyId lobbyId, PlayerId playerId) {
        log.info("[{}] JOIN_LOBBY received for lobby {} by player {}",
                CLASS_NAME, lobbyId.id(), playerId.id());

        try {
            Lobby lobby = joinLobbyUseCase.joinLobby(lobbyId, playerId);

            LobbyEvent event = new LobbyEvent(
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

            lobbySocketPublisher.publish(event);

            log.info("[{}] Player {} successfully joined lobby {}",
                    CLASS_NAME, playerId.id(), lobbyId.id());
        } catch (IllegalStateException e) {
            log.warn("[{}] Failed to join lobby {}: {}",
                    CLASS_NAME, lobbyId.id(), e.getMessage());
            // Optionally publish error event
        } catch (Exception e) {
            log.error("[{}] Unexpected error joining lobby {}: {}",
                    CLASS_NAME, lobbyId.id(), e.getMessage());
        }
    }

    /**
     * Handles "SET_MODE" messages sent from the lobby UI.
     *
     * <p>Flow:</p>
     * <ol>
     *     <li>Validate requester (must be owner) via {@link ChooseLobbyModeUseCase}</li>
     *     <li>Let the domain {@link Lobby} decide the new mode and status</li>
     *     <li>Persist changes via repository ports</li>
     *     <li>Publish a {@link LobbyEvent} over WebSocket so all clients update</li>
     * </ol>
     *
     * @param lobbyId the unique identifier of the lobby
     * @param requesterId the unique identifier of the player requesting the mode change
     * @param message the WebSocket message containing the new lobby mode
     */
    private void handleSetMode(LobbyId lobbyId, PlayerId requesterId, LobbyClientMessage message) {
        LobbyMode mode = message.payload() != null ? message.payload().mode() : null;

        if (mode == null || mode == LobbyMode.UNDECIDED) {
            log.warn("[{}] Ignoring SET_MODE with null/UNDECIDED mode for lobby {}", CLASS_NAME, lobbyId.id());
            return;
        }

        log.debug("[{}] Player {} sets mode {} for lobby {} via WebSocket",
                CLASS_NAME, requesterId.id(), mode, lobbyId.id());

        Lobby lobby = chooseLobbyModeUseCase.chooseMode(lobbyId, requesterId, mode.name());

        LobbyEvent event = new LobbyEvent(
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

        lobbySocketPublisher.publish(event);
    }

    /**
     * Handles "SET_AI_DIFFICULTY" messages sent from the lobby UI.
     *
     * <p>Flow:</p>
     * <ol>
     *     <li>Validate requester (must be owner) via {@link ChooseAIDifficultyUseCase}</li>
     *     <li>Let the domain {@link Lobby} decide the new AI difficulty</li>
     *     <li>Persist changes via repository ports</li>
     *     <li>Publish a {@link LobbyEvent} over WebSocket so all clients update</li>
     * </ol>
     *
     * @param lobbyId the unique identifier of the lobby
     * @param requesterId the unique identifier of the player requesting the difficulty change
     * @param message the WebSocket message containing the new AI difficulty
     */
    private void handleSetAIDifficulty(LobbyId lobbyId, PlayerId requesterId, LobbyClientMessage message) {
        var difficulty = message.payload() != null ? message.payload().aiDifficulty() : null;

        if (difficulty == null) {
            log.warn("[{}] Ignoring SET_AI_DIFFICULTY with null difficulty for lobby {}", CLASS_NAME, lobbyId.id());
            return;
        }

        log.debug("[{}] Player {} sets AI difficulty {} for lobby {} via WebSocket",
                CLASS_NAME, requesterId.id(), difficulty, lobbyId.id());

        try {
            Lobby lobby = chooseAIDifficultyUseCase.chooseDifficulty(lobbyId, requesterId, difficulty.name());

            LobbyEvent event = new LobbyEvent(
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

            lobbySocketPublisher.publish(event);

            log.info("[{}] AI difficulty set to {} for lobby {} by player {}",
                    CLASS_NAME, difficulty, lobbyId.id(), requesterId.id());

        } catch (IllegalStateException e) {
            log.warn("[{}] Failed to set AI difficulty for lobby {}: {}",
                    CLASS_NAME, lobbyId.id(), e.getMessage());
        } catch (Exception e) {
            log.error("[{}] Unexpected error setting AI difficulty for lobby {}: {}",
                    CLASS_NAME, lobbyId.id(), e.getMessage(), e);
        }
    }

    /**
     * Handles "START_GAME" messages.
     *
     * <p>
     * Future implementation will:
     * <ul>
     *   <li>Load the lobby via GetLobbyUseCase</li>
     *   <li>Ensure {@code requesterId} is the lobby owner</li>
     *   <li>Create a game session (AI vs MULTIPLAYER logic based on {@code lobby.getMode()})</li>
     *   <li>Delete the lobby after the game session has been created</li>
     * </ul>
     * </p>
     *
     * @param lobbyId     the unique identifier of the lobby
     * @param requesterId the unique identifier of the player requesting to start the game
     */
    private void handleStartGame(LobbyId lobbyId, PlayerId requesterId) {
        log.info("[{}] START_GAME received for lobby {} by player {}",
                CLASS_NAME, lobbyId.id(), requesterId.id());

        try {
            CreateGameSessionCommand command = new CreateGameSessionCommand(
                    lobbyId.id(),
                    requesterId.id()
            );

            CreateGameSessionResult result = createGameSessionUseCase.CreateGameSession(command);

            lobbySocketPublisher.publish(result.lobbyEvent());

            log.info("[{}] Game started from lobby {}", CLASS_NAME, lobbyId.id());

        } catch (IllegalStateException e) {
            log.warn("[{}] Failed to start game for lobby {}: {}",
                    CLASS_NAME, lobbyId.id(), e.getMessage());
        } catch (Exception e) {
            log.error("[{}] Unexpected error starting game for lobby {}: {}",
                    CLASS_NAME, lobbyId.id(), e.getMessage(), e);
        }
    }

}