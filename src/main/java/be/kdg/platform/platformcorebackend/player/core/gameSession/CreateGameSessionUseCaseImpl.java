package be.kdg.platform.platformcorebackend.player.core.gameSession;

import be.kdg.platform.platformcorebackend.player.adapter.out.lobby.dto.LobbyEvent;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.*;
import be.kdg.platform.platformcorebackend.player.domain.enums.AIDifficulty;
import be.kdg.platform.platformcorebackend.player.domain.enums.GameMessageType;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionPlayerType;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionSide;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.CreateGameSessionResult;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameMessage;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameStats;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.createGameSession.CreateGameSessionCommand;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.createGameSession.CreateGameSessionUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.CreateGameSessionPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.UpdateGameSessionPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameStats.LoadPlayerGameStatsPort;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LoadLobbyPort;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import be.kdg.platform.platformcorebackend.player.core.messageQueue.GameMessagePublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * Updated implementation using RabbitMQ for game communication.
 *
 * Flow:
 * 1. Create GameSession in database
 * 2. Send GAME_STARTED message to Python via RabbitMQ
 * 3. Return immediately (async)
 * 4. Wait for Python to respond with GAME_READY message
 * 5. Frontend listens to WebSocket for GAME_READY event
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateGameSessionUseCaseImpl implements CreateGameSessionUseCase {

    private static final String CLASS_NAME = CreateGameSessionUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final CreateGameSessionPort createGameSessionPort;
    private final UpdateGameSessionPort updateGameSessionPort;
    private final GameMessagePublisher gameMessagePublisher;
    private final LoadPlayerPort loadPlayerPort;
    private final LoadLobbyPort loadLobbyPort;
    private final LoadPlayerGameStatsPort loadPlayerGameStatsPort;

    @Override
    public CreateGameSessionResult CreateGameSession(CreateGameSessionCommand command) {
        log.info("[{}] Creating GameSession for lobbyId={}",
                CLASS_NAME, command.lobbyId());

        // 1. Load lobby to get game and player information
        Lobby lobby = loadLobbyPort.loadById(command.lobbyId())
                .orElseThrow(() -> new IllegalStateException("Lobby not found: " + command.lobbyId()));

        // 2. Validate lobby state
        if (lobby.getStatus() != LobbyStatus.READY_TO_START) {
            throw new IllegalStateException("Lobby is not ready to start game");
        }

        // 3. Get owner and opponent
        PlayerId ownerId = lobby.getOwnerPlayerId();
        PlayerId opponentId = lobby.getOpponentPlayerId();

        // 4. Verify requester is the owner
        PlayerId requesterId = new PlayerId(command.requesterId());
        if (!requesterId.equals(ownerId)) {
            throw new IllegalStateException("Only lobby owner can start the game");
        }

        // 5. Get game ID from lobby
        GameId gameId = lobby.getGameId();

        // 6. Generate unique match ID
        UUID matchId = UUID.randomUUID();
        GameMatchId gameMatchId = new GameMatchId(matchId);

        // 7. Determine game mode from lobby
        GameSessionMode mode = determineGameMode(lobby);

        // 8. Build players list (without URLs yet - Python will provide them)
        List<GameSessionPlayer> players = buildPlayers(ownerId, opponentId, mode, lobby.getAidifficulty());

        // 9. Create session entity
        String callback = "localhost:5173/game-summary/" + UUID.randomUUID();

        GameSession session = GameSession.create(
                gameMatchId,
                gameId,
                players,
                mode,
                callback
        );

        // 10. Persist session with PENDING status
        createGameSessionPort.create(session);

        // 11. Mark as started (status: PENDING → IN_PROGRESS)
        session.start();
        updateGameSessionPort.update(session);

        // 12. Send GAME_SETUP message to Python via RabbitMQ
        sendGameSetupMessage(session, mode, lobby.getAidifficulty());

        // 13. Build redirect URLs for both players
        String redirectForOwner = String.format("/game/%s/player/%s",
                gameMatchId.id(),
                ownerId.id());

        // For AI mode, there is no opponent player (opponent is null)
        String redirectForOpponent = null;
        UUID opponentUuid = null;

        if (mode == GameSessionMode.MULTIPLAYER && opponentId != null) {
            redirectForOpponent = String.format("/game/%s/player/%s",
                    gameMatchId.id(),
                    opponentId.id());
            opponentUuid = opponentId.id();
        }

        // 14. Create GAME_STARTED event
        LobbyEvent event = new LobbyEvent(
                command.lobbyId().toString(),
                gameMatchId.id().toString(),
                LobbyStatus.STARTED,
                lobby.getMode(),
                lobby.getAidifficulty(),
                ownerId.id(),
                opponentUuid,
                redirectForOwner,
                redirectForOpponent
        );

        log.info("[{}] GameSession {} created. Waiting for Python to initialize game...",
                CLASS_NAME, matchId);
        log.info("[{}] Redirect URLs - Owner: {}, Opponent: {}",
                CLASS_NAME, redirectForOwner, redirectForOpponent);

        return new CreateGameSessionResult(session, event);
    }

    /**
     * Determine game mode from lobby configuration.
     */
    private GameSessionMode determineGameMode(Lobby lobby) {
        return switch (lobby.getMode()) {
            case MULTIPLAYER -> GameSessionMode.MULTIPLAYER;
            case AI -> GameSessionMode.AI;
            case UNDECIDED -> throw new IllegalStateException(
                    "Cannot start game: Lobby mode is still undecided"
            );
        };
    }

    /**
     * Build player list for the game session.
     * Note: playerUrl will be null initially - Python will provide actual URLs.
     */
    private List<GameSessionPlayer> buildPlayers(
            PlayerId ownerId,
            PlayerId opponentId,
            GameSessionMode mode,
            AIDifficulty aiDifficulty
    ) {
        List<GameSessionPlayer> players = new ArrayList<>();

        // Player 1 (owner)
        players.add(new GameSessionPlayer(
                ownerId,
                GameSessionPlayerType.HUMAN,
                AIDifficulty.NON,
                GameSessionSide.P1,
                null  // URL will be set when Python responds with GAME_READY
        ));

        // Player 2 (opponent or AI)
        if (mode == GameSessionMode.MULTIPLAYER) {
            players.add(new GameSessionPlayer(
                    opponentId,
                    GameSessionPlayerType.HUMAN,
                    AIDifficulty.NON,
                    GameSessionSide.P2,
                    null
            ));
        } else if (mode == GameSessionMode.AI) {
            players.add(new GameSessionPlayer(
                    null,  // No playerId for AI
                    GameSessionPlayerType.AI,
                    aiDifficulty,  // Use actual AI difficulty from lobby
                    GameSessionSide.P2,
                    null
            ));
        }

        return players;
    }

    /**
     * Send GAME_SETUP message to Python game via RabbitMQ.
     */
    private void sendGameSetupMessage(GameSession session, GameSessionMode mode, AIDifficulty aiDifficulty) {
        try {
            // Build player payload with names and details

            List<Map<String, Object>> playerPayload = buildPlayerPayload(session.getPlayers(), session.getGameId());

            // Build complete message payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("matchId", session.getGameMatchId().id().toString());
            payload.put("mode", mode.toString());
            payload.put("players", playerPayload);
            payload.put("gameConfig", buildGameConfig(mode, aiDifficulty));

            // Create GameMessage
            GameMessage message = GameMessage.builder()
                    .gameId(session.getGameId().id())
                    .playerId(null)  // System message
                    .type(GameMessageType.GAME_SETUP)
                    .timestamp(Instant.now())
                    .payload(payload)
                    .build();

            // Send to Python via RabbitMQ
            gameMessagePublisher.sendToGame(session.getGameId().id(), message);

            log.info("[{}] Sent GAME_SETUP message for match {} to Python game",
                    CLASS_NAME, session.getGameMatchId().id());

        } catch (Exception e) {
            log.error("[{}] Failed to send GAME_SETUP message for match {}: {}",
                    CLASS_NAME, session.getGameMatchId().id(), e.getMessage(), e);

            // Mark session as failed
            session.fail("Failed to communicate with game service");
            updateGameSessionPort.update(session);

            throw new RuntimeException("Failed to start game", e);
        }
    }

    /**
     * Build game-specific configuration.
     */
    private Map<String, Object> buildGameConfig(GameSessionMode mode, AIDifficulty aiDifficulty) {
        Map<String, Object> config = new HashMap<>();

        if (mode == GameSessionMode.AI) {
            // Send both the enum name and the numeric value to Python
            config.put("difficulty", aiDifficulty.name());
            config.put("difficultyValue", aiDifficulty.getValue());
        }

        return config;
    }
    /**
     * Build player payload for RabbitMQ message.
     * Includes player ID, name, side, and type.
     */
    private List<Map<String, Object>> buildPlayerPayload(List<GameSessionPlayer> players, GameId gameId) {
        return players.stream()
                .map(player -> {
                    Map<String, Object> playerData = new HashMap<>();

                    if (player.playerId() != null) {
                        // Human player
                        Player fullPlayer = loadPlayerPort.findById(player.playerId())
                                .orElseThrow(() -> new IllegalStateException(
                                        "Player not found: " + player.playerId().id()
                                ));

                        PlayerId playerId = player.playerId();

                        playerData.put("playerId", playerId.id().toString());
                        playerData.put("playerName", fullPlayer.getPlayerInfo().name());
                        playerData.put("playerDiscriminator", fullPlayer.getPlayerInfo().discriminator());
                        playerData.put("playerPfpUrl", fullPlayer.getPlayerInfo().avatarUrl());

                        //LoadPlayerStats for Achievements
                        PlayerGameStats pgs = loadPlayerGameStatsPort.loadByPlayerIdAndGameId(playerId, gameId)
                                .orElse(null);

                        playerData.put("playerWins", pgs != null ? pgs.getWins() : 0);
                        playerData.put("playerGamesPlayed", pgs != null ? pgs.getGamesPlayed() : 0);
                    } else {
                        // AI player
                        playerData.put("playerId", null);
                        playerData.put("playerName", "AI Opponent ["+player.difficulty()+"]" );
                    }

                    playerData.put("side", player.side().getNumber());

                    playerData.put("playerType", player.type().toString());

                    // Include AI difficulty information
                    if (player.type() == GameSessionPlayerType.AI && player.difficulty() != null) {
                        playerData.put("aiDifficulty", player.difficulty().name());
                        playerData.put("aiDifficultyValue", player.difficulty().getValue());
                    }


                    log.debug("[{}] playerData: {}", CLASS_NAME, playerData);
                    return playerData;
                })
                .toList();
    }

}