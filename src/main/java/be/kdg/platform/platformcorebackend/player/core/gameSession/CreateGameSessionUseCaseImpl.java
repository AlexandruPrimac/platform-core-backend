package be.kdg.platform.platformcorebackend.player.core.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessage;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.enums.GameMessageType;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionPlayerType;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionSide;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.CreateGameSessionResult;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.CreateGameSessionCommand;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.CreateGameSessionUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.CreateGameSessionPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.UpdateGameSessionPort;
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

    private final CreateGameSessionPort createGameSessionPort;
    private final UpdateGameSessionPort updateGameSessionPort;
    private final GameMessagePublisher gameMessagePublisher;
    private final LoadPlayerPort loadPlayerPort;

    @Override
    public CreateGameSessionResult CreateGameSession(CreateGameSessionCommand command) {
        log.info("[{}] Creating GameSession for gameId={}, mode={}",
                CLASS_NAME, command.gameId(), command.mode());

        // 1. Generate unique match ID
        UUID matchId = UUID.randomUUID();
        GameMatchId gameMatchId = new GameMatchId(matchId);
        GameId gameId = new GameId(command.gameId());

        // 2. Build players list (without URLs yet - Python will provide them)
        List<GameSessionPlayer> players = buildPlayers(command, gameId, gameMatchId);

        // 3. Create session entity
        String callback = "localhost:5173/game-summary/" + UUID.randomUUID();


        GameSession session = GameSession.create(
                gameMatchId,
                gameId,
                players,
                command.mode(),
                callback
        );

        // 4. Persist session with PENDING status
        createGameSessionPort.create(session);

        // 5. Mark as started (status: PENDING → IN_PROGRESS)
        session.start();
        updateGameSessionPort.update(session);

        // 6. Send GAME_SETUP message to Python via RabbitMQ
        sendGameSetupMessage(session, command);

        // 7. Return result (frontend will wait for GAME_READY event)
        log.info("[{}] GameSession {} created. Waiting for Python to initialize game...",
                CLASS_NAME, matchId);

        return new CreateGameSessionResult(session, null);
    }

    /**
     * Build player list for the game session.
     * Note: playerUrl will be null initially - Python will provide actual URLs.
     */
    private List<GameSessionPlayer> buildPlayers(
            CreateGameSessionCommand command,
            GameId gameId,
            GameMatchId gameMatchId
    ) {
        List<GameSessionPlayer> players = new ArrayList<>();

        // Player 1 (always present)
        PlayerId player1Id = new PlayerId(command.player1Id());
        players.add(new GameSessionPlayer(
                player1Id,
                GameSessionPlayerType.HUMAN,
                GameSessionSide.P1,
                null  // URL will be set when Python responds with GAME_READY
        ));

        // Player 2 (for multiplayer mode)
        if (command.mode() == GameSessionMode.MULTIPLAYER) {
            PlayerId player2Id = new PlayerId(command.player2Id());
            players.add(new GameSessionPlayer(
                    player2Id,
                    GameSessionPlayerType.HUMAN,
                    GameSessionSide.P2,
                    null  // URL will be set when Python responds with GAME_READY
            ));
        } else if (command.mode() == GameSessionMode.AI) {
            // AI player placeholder
            players.add(new GameSessionPlayer(
                    null,  // No playerId for AI
                    GameSessionPlayerType.AI,
                    GameSessionSide.P2,
                    null
            ));
        }

        return players;
    }

    /**
     * Send GAME_SETUP message to Python game via RabbitMQ.
     *
     * Python will:
     * 1. Create game instance
     * 2. Generate player URLs
     * 3. Send GAME_READY message back
     */
    private void sendGameSetupMessage(GameSession session, CreateGameSessionCommand command) {
        try {
            // Build player payload with names and details
            List<Map<String, Object>> playerPayload = buildPlayerPayload(session.getPlayers());

            // Build complete message payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("matchId", session.getGameMatchId().id().toString());
            payload.put("mode", command.mode().toString());
            payload.put("players", playerPayload);
            payload.put("gameConfig", buildGameConfig(command));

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
     * Build player payload for RabbitMQ message.
     * Includes player ID, name, side, and type.
     */
    private List<Map<String, Object>> buildPlayerPayload(List<GameSessionPlayer> players) {
        return players.stream()
                .map(player -> {
                    Map<String, Object> playerData = new HashMap<>();

                    if (player.playerId() != null) {
                        // Human player
                        Player fullPlayer = loadPlayerPort.findById(player.playerId())
                                .orElseThrow(() -> new IllegalStateException(
                                        "Player not found: " + player.playerId().id()
                                ));

                        playerData.put("playerId", player.playerId().id().toString());
                        playerData.put("playerName", fullPlayer.getPlayerInfo().name());
                    } else {
                        // AI player
                        playerData.put("playerId", null);
                        playerData.put("playerName", "AI Opponent");
                    }

                    playerData.put("side", player.side().toString());
                    playerData.put("playerType", player.type().toString());

                    return playerData;
                })
                .toList();
    }

    /**
     * Build game-specific configuration.
     * Can include difficulty, time limits, etc.
     */
    private Map<String, Object> buildGameConfig(CreateGameSessionCommand command) {
        Map<String, Object> config = new HashMap<>();

        // Add any game-specific config here
        if (command.mode() == GameSessionMode.AI) {
            config.put("difficulty", "MEDIUM");  // Could be from command
        }

        // Could add time limits, board size, etc.
        // config.put("timeLimit", 600);
        // config.put("boardSize", "3x3");

        return config;
    }
}