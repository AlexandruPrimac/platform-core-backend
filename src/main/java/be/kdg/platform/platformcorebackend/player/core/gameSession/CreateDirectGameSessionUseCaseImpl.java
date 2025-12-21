package be.kdg.platform.platformcorebackend.player.core.gameSession;

import be.kdg.platform.platformcorebackend.player.core.messageQueue.GameMessagePublisher;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameMessage;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameStats;
import be.kdg.platform.platformcorebackend.player.domain.enums.AIDifficulty;
import be.kdg.platform.platformcorebackend.player.domain.enums.GameMessageType;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionPlayerType;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionSide;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.CreateDirectGameSessionResult;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.gameSession.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.createGameSessionExternalGame.CreateDirectGameSessionCommand;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.createGameSessionExternalGame.CreateDirectGameSessionUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.CreateGameSessionPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.UpdateGameSessionPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameStats.LoadPlayerGameStatsPort;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;

/**
 * Implementation for creating game sessions directly without going through the lobby system.
 * Used for external ACL games (like Chess) that support local/single-player gameplay.
 * <p>
 * Flow:
 * 1. Verify game has external_acl = true
 * 2. Create GameSession directly with AI opponent
 * 3. Send GAME_SETUP message to game via RabbitMQ
 * 4. Return redirect URL for player
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateDirectGameSessionUseCaseImpl implements CreateDirectGameSessionUseCase {

    private static final String CLASS_NAME = CreateDirectGameSessionUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadGameCatalogPort loadGameCatalogPort;
    private final CreateGameSessionPort createGameSessionPort;
    private final UpdateGameSessionPort updateGameSessionPort;
    private final GameMessagePublisher gameMessagePublisher;
    private final LoadPlayerPort loadPlayerPort;
    private final LoadPlayerGameStatsPort loadPlayerGameStatsPort;
    private final RestTemplate restTemplate;

    @Override
    public CreateDirectGameSessionResult createDirectGameSession(CreateDirectGameSessionCommand command) {
        GameId gameId = new GameId(command.gameId());
        PlayerId playerId = new PlayerId(command.playerId());

        log.info("[{}] Creating direct game session for gameId={}, playerId={}",
                CLASS_NAME, gameId.id(), playerId.id());

        // 1. Load game from catalog and verify external_acl = true
        GameCatalogEntry game = loadGameCatalogPort.findById(gameId)
                .orElseThrow(() -> new IllegalStateException("Game not found: " + gameId.id()));

        if (!Boolean.TRUE.equals(game.externalAcl())) {
            throw new IllegalStateException(
                    "Game " + game.name() + " does not support direct play. Use lobby system instead.");
        }

        log.debug("[{}] Game {} supports external ACL, proceeding with direct session creation",
                CLASS_NAME, game.name());

        // 2. Generate unique match ID
        UUID matchId = UUID.randomUUID();
        GameMatchId gameMatchId = new GameMatchId(matchId);

        // 3. Create AI opponent mode by default for external ACL games
        GameSessionMode mode = GameSessionMode.AI;
        AIDifficulty aiDifficulty = AIDifficulty.EASY; // Default to easy difficulty

        // 4. Build players list (human player + AI opponent)
        List<GameSessionPlayer> players = buildPlayers(playerId, mode, aiDifficulty);

        // 5. Create session entity
        String callback = "localhost:5173/game-summary/" + UUID.randomUUID();

        GameSession session = GameSession.create(
                gameMatchId,
                gameId,
                players,
                mode,
                callback
        );

        // 6. Persist session with CREATED status
        createGameSessionPort.create(session);

        // 7. Mark as started (status: CREATED → STARTED)
        session.start();
        updateGameSessionPort.update(session);

        // 8. Send GAME_SETUP message to game via RabbitMQ
        sendGameSetupMessage(session, mode, aiDifficulty);

        // 9. Call chess game API to set up player information
        // The chess game uses our matchId as its gameId
        setupExternalGame(session, playerId);

        // 10. Build full game URL using our matchId (chess game uses this as its gameId)
        // Chess frontend expects: http://localhost:3333/game/{matchId}
        String gameUrl = String.format("http://localhost:3333/game/%s",
                gameMatchId.id());  // Chess game uses our matchId as its gameId

        log.info("[{}] Direct GameSession {} created successfully. Game URL: {}",
                CLASS_NAME, matchId, gameUrl);

        return new CreateDirectGameSessionResult(session, gameUrl);
    }

    /**
     * Build player list for the direct game session.
     * Includes the human player and an AI opponent.
     */
    private List<GameSessionPlayer> buildPlayers(
            PlayerId playerId,
            GameSessionMode mode,
            AIDifficulty aiDifficulty
    ) {
        List<GameSessionPlayer> players = new ArrayList<>();

        // Player 1 (human player)
        players.add(new GameSessionPlayer(
                playerId,
                GameSessionPlayerType.HUMAN,
                AIDifficulty.NON,
                GameSessionSide.P1,
                null  // URL will be set when game responds with GAME_READY
        ));

        // Player 2 (AI opponent)
        players.add(new GameSessionPlayer(
                null,  // No playerId for AI
                GameSessionPlayerType.AI,
                aiDifficulty,
                GameSessionSide.P2,
                null
        ));

        return players;
    }

    /**
     * Send GAME_SETUP message to the game via RabbitMQ.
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

            // Send to game via RabbitMQ
            gameMessagePublisher.sendToGame(session.getGameId().id(), message);

            log.info("[{}] Sent GAME_SETUP message for direct match {} to game",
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

                        // Load player stats for achievements
                        PlayerGameStats pgs = loadPlayerGameStatsPort.loadByPlayerIdAndGameId(playerId, gameId)
                                .orElse(null);

                        playerData.put("playerWins", pgs != null ? pgs.getWins() : 0);
                        playerData.put("playerGamesPlayed", pgs != null ? pgs.getGamesPlayed() : 0);
                    } else {
                        // AI player
                        playerData.put("playerId", null);
                        playerData.put("playerName", "AI Opponent [" + player.difficulty() + "]");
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

    /**
     * Calls the external chess game API to set up player information.
     * White player = actual human player
     * Black player = dummy AI player (local play, stats not tracked)
     * <p>
     * Note: The chess game uses our matchId as its gameId
     */
    private void setupExternalGame(GameSession session, PlayerId whitePlayerId) {
        try {
            // Get the white player details
            Player whitePlayer = loadPlayerPort.findById(whitePlayerId)
                    .orElseThrow(() -> new IllegalStateException(
                            "Player not found: " + whitePlayerId.id()
                    ));

            // Build the request payload
            Map<String, Object> setupRequest = new HashMap<>();
            setupRequest.put("whitePlayerId", whitePlayerId.id().toString());
            // Send username with discriminator (e.g., "tanguy#00000")
            String whitePlayerNameWithDiscriminator = whitePlayer.getPlayerInfo().name() + "#" +
                    whitePlayer.getPlayerInfo().discriminator();
            setupRequest.put("whitePlayerName", whitePlayerNameWithDiscriminator);

            // For local play, use a dummy black player ID
            setupRequest.put("blackPlayerId", "00000000-0000-0000-0000-000000000000");
            setupRequest.put("blackPlayerName", "Local AI Player");

            // Get the backend URL from game catalog (e.g., "http://localhost:6969" for chess)
            String hostUrl = loadGameCatalogPort.findById(session.getGameId())
                    .map(game -> game.hostUrl())
                    .orElseThrow(() -> new IllegalStateException("Game not found in catalog"));

            // Construct the API endpoint URL for creating the game
            String baseUrl = hostUrl.replace("/play", "");  // Clean up if needed
            String setupUrl = String.format("%s/api/games/%s", baseUrl, session.getGameMatchId().id());

            // Set up HTTP headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(setupRequest, headers);

            // Make the HTTP POST call to chess game API and get the response
            log.info("[{}] Calling chess game API to set up game: POST {}", CLASS_NAME, setupUrl);
            log.debug("[{}] Setup request payload: {}", CLASS_NAME, setupRequest);

            var response = restTemplate.postForEntity(setupUrl, request, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Failed to create chess game: " + response.getStatusCode());
            }

            log.info("[{}] Successfully set up external chess game with matchId: {}",
                    CLASS_NAME, session.getGameMatchId().id());

        } catch (Exception e) {
            log.error("[{}] Failed to set up external game: {}", CLASS_NAME, e.getMessage(), e);

            // Mark session as failed
            session.fail("Failed to set up external game");
            updateGameSessionPort.update(session);

            throw new RuntimeException("Failed to set up external game", e);
        }
    }
}
