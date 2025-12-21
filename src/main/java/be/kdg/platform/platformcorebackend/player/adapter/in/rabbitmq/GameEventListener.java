package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq;

import be.kdg.platform.platformcorebackend.player.adapter.in.request.gameSession.FinishGameSessionRequest;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessage;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.enums.GameMessageType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.achievement.UnlockAchievementUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.achievement.UpdateAchievementProgressUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.FinishGameSessionUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.LoadGameSessionPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.UpdateGameSessionPort;
import be.kdg.platform.platformcorebackend.player.adapter.out.lobby.LobbySocketPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Listens to messages from Python game instances via RabbitMQ.
 *
 * Handles:
 * - GAME_READY: Python confirms game is initialized
 * - GAME_FINISHED: Python reports game completion
 * - GAME_STATE_UPDATE: Optional real-time updates
 * - GAME_ERROR: Python reports errors
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GameEventListener {

    private static final String CLASS_NAME = GameEventListener.class.getSimpleName();

    /// Ports
    private final LoadGameSessionPort loadGameSessionPort;
    private final UpdateGameSessionPort updateGameSessionPort;

    /// UseCases
    private final FinishGameSessionUseCase finishGameSessionUseCase;
    private final UnlockAchievementUseCase unlockAchievementUseCase;
    private final UpdateAchievementProgressUseCase updateAchievementProgressUseCase;
    private final AchievementPayloadParser achievementPayloadParser;

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Listens to the inbound queue for messages from Python games.
     * Queue name should be configured dynamically per game.
     * Uses the default virtual host (/) connection factory.
     */
    @RabbitListener(
            queues = "${game.queues.platform-inbound}",
            containerFactory = "defaultRabbitListenerContainerFactory"
    )
    public void handleGameEvent(GameMessage message) {
        log.info("[{}] Received game event: type={}, gameId={}",
                CLASS_NAME, message.getType(), message.getGameId());

        try {
            switch (message.getType()) {
                case GAME_READY -> handleGameReady(message);
                case GAME_ENDED -> handleGameEnded(message);
                case GAME_ERROR -> handleGameError(message);
                default -> log.warn("[{}] Unknown game event type: {}", CLASS_NAME, message.getType());
            }
        } catch (Exception e) {
            log.error("[{}] Error processing game event: {}", CLASS_NAME, e.getMessage(), e);
        }
    }

    /**
     * Handle GAME_READY message from Python.
     *
     * Python sends this after creating the game instance and includes:
     * - Player-specific URLs for accessing the game
     * - Game instance status
     */
    private void handleGameReady(GameMessage message) {
        String matchIdStr = (String) message.getPayload().get("matchId");
        UUID matchId = UUID.fromString(matchIdStr);

        log.info("[{}] Processing GAME_READY for match {}", CLASS_NAME, matchId);

        // 1. Load game session
        GameSession session = loadGameSessionPort.loadById(new GameMatchId(matchId))
                .orElseThrow(() -> new IllegalStateException("Session not found: " + matchId));

        // 2. Extract player URLs from Python's response (if present)
        List<Map<String, String>> pythonPlayers =
                (List<Map<String, String>>) message.getPayload().get("players");

        // 3. Update session with player URLs (only if provided by the game)
        if (pythonPlayers != null) {
            updatePlayerUrls(session, pythonPlayers);
        } else {
            log.debug("[{}] No player URLs provided in GAME_READY message (external ACL game)", CLASS_NAME);
        }

        // 4. Mark session as ready (only if not already ready)
        if (!session.isReady()) {
            session.markAsReady();
            updateGameSessionPort.update(session);
        } else {
            log.debug("[{}] Session {} is already ready, skipping status update", CLASS_NAME, matchId);
        }

        // 5. Notify frontend via WebSocket
        notifyGameReady(session);

        log.info("[{}] Game {} is ready. Notified players.", CLASS_NAME, matchId);
    }

    /**
     * Update player URLs in the session based on Python's response.
     */
    private void updatePlayerUrls(GameSession session, List<Map<String, String>> pythonPlayers) {
        for (Map<String, String> pythonPlayer : pythonPlayers) {
            String playerIdStr = pythonPlayer.get("playerId");
            String playerUrl = pythonPlayer.get("playerUrl");

            if (playerIdStr == null) {
                // AI player, skip
                continue;
            }

            UUID playerId = UUID.fromString(playerIdStr);
            PlayerId playerIdObj = new PlayerId(playerId);

            // Update player URL using GameSession method
            session.updatePlayerUrl(playerIdObj, playerUrl);
        }
    }

    /**
     * Send GAME_READY event to frontend via WebSocket.
     */
    private void notifyGameReady(GameSession session) {
        Map<String, Object> event = new HashMap<>();
        event.put("type", "GAME_READY");
        event.put("matchId", session.getGameMatchId().id().toString());
        event.put("gameId", session.getGameId().id().toString());
        event.put("status", "READY");

        // Add player URLs
        List<Map<String, String>> playerUrls = session.getPlayers().stream()
                .filter(p -> p.playerUrl() != null)
                .map(p -> Map.of(
                        "playerId", p.playerId().id().toString(),
                        "playerUrl", p.playerUrl()
                ))
                .toList();

        event.put("players", playerUrls);

        // Send to lobby topic (players are waiting there)
        String destination = "/topic/game-sessions/" + session.getGameMatchId().id();
        messagingTemplate.convertAndSend(destination, event);

        log.debug("[{}] Sent GAME_READY event to {}", CLASS_NAME, destination);
    }

    /**
     * Handle GAME_ENDED message from Python.
     *
     * Python sends this when the game ends, including:
     * - Final outcome (WIN/LOSS/DRAW)
     * - Winner information
     * - Game statistics
     * - Unlocked achievements
     */
    private void handleGameEnded(GameMessage message) {
        String matchIdStr = (String) message.getPayload().get("matchId");
        UUID matchId = UUID.fromString(matchIdStr);

        log.info("[{}] Processing GAME_ENDED for match {}", CLASS_NAME, matchId);
        log.debug("[{}] Payload: {}", CLASS_NAME, message);

        // 1. Load game session
        GameSession session = loadGameSessionPort.loadById(new GameMatchId(matchId))
                .orElseThrow(() -> new IllegalStateException("Session not found: " + matchId));

        // 2. Extract game results
        String outcome = (String) message.getPayload().get("outcome");
        String status = (String) message.getPayload().get("status");
        Map<String, Object> stats = (Map<String, Object>) message.getPayload().get("stats");

        // Handle winner field - can be either a String (chess) or a Map (Python games)
        Object winnerObj = message.getPayload().get("winner");
        Map<String, Object> winnerData = null;
        String winnerId = null;

        if (winnerObj instanceof Map) {
            // Python game format: winner is a Map with playerId
            winnerData = (Map<String, Object>) winnerObj;
            winnerId = winnerData != null ? (String) winnerData.get("playerId") : null;
        } else if (winnerObj instanceof String) {
            // Chess game format: winner is just a String ("WHITE", "BLACK", "DRAW")
            String winnerString = (String) winnerObj;
            winnerData = new HashMap<>();
            winnerData.put("winner", winnerString);

            // Map chess winner to platform player ID
            // White player is always the real player (P1), black is AI
            if ("WHITE".equals(winnerString)) {
                // Real player won - find the white player from session
                winnerId = session.getPlayers().stream()
                        .filter(p -> p.playerId() != null) // Real player, not AI
                        .findFirst()
                        .map(p -> p.playerId().id().toString())
                        .orElse(null);
            } else {
                // BLACK won or DRAW - no winner ID (player lost or draw)
                winnerId = null;
            }

            // Build basic stats for chess games if not provided
            if (stats == null) {
                stats = new HashMap<>();
                Object totalMoves = message.getPayload().get("totalMoves");
                Object finalFen = message.getPayload().get("finalFen");
                Object endReason = message.getPayload().get("endReason");

                if (totalMoves != null) stats.put("totalMoves", totalMoves);
                if (finalFen != null) stats.put("finalFen", finalFen);
                if (endReason != null) stats.put("endReason", endReason);
            }
        }

        List<Map<String, Object>> achievements = (List<Map<String, Object>>) message.getPayload().get("achievements");

        log.debug("[{}] Outputs {}, {}, {}", CLASS_NAME, outcome, stats, winnerData);

        // 3. Update session with results
        FinishGameSessionRequest request = new FinishGameSessionRequest(outcome, winnerId, stats, status, winnerData, achievements);
        finishGameSessionUseCase.finish(matchId, request);

        // 4. Process achievements (if any)
        processAchievements(message.getPayload());

        // 5. Notify frontend
        notifyGameEnded(session, outcome, stats);


        log.info("[{}] Game {} ended with outcome: {}", CLASS_NAME, matchId, outcome);
    }

    /**
     * Process achievement unlocks from game results.
     * <p>
     * Parses and validates the payload, then processes each valid achievement.
     */
    private void processAchievements(Map<String, Object> payload) {
        achievementPayloadParser.parse(payload)
                .ifPresent(this::processValidatedAchievements);
    }

    /**
     * Processes a validated achievement payload.
     *
     * @param payload Parsed and validated achievement payload
     */
    private void processValidatedAchievements(AchievementPayload payload) {
        payload.achievements().forEach(achievement ->
                processAchievement(payload.gameId(), achievement)
        );
    }

    /**
     * Processes a single validated achievement.
     *
     * @param gameId      The game ID
     * @param achievement The validated achievement data
     */
    private void processAchievement(GameId gameId, AchievementData achievement) {
        log.info("[{}] Processing achievement [{}] (type={}) for player [{}] in game [{}]",
                CLASS_NAME,
                achievement.achievementKey(),
                achievement.type(),
                achievement.playerId().id(),
                gameId.id());

        switch (achievement.type()) {
            case BINARY -> processBinaryAchievement(gameId, achievement);
            case CUMULATIVE -> processCumulativeAchievement(gameId, achievement);
        }
    }

    /**
     * Processes a BINARY achievement.
     * <p>
     * Only unlocks if completed flag is true or absent.
     *
     * @param gameId      The game ID
     * @param achievement The achievement data
     */
    private void processBinaryAchievement(GameId gameId, AchievementData achievement) {
        if (achievement.completed().isPresent() && !achievement.completed().get()) {
            log.debug("[{}] Skipping BINARY achievement [{}] because completed=false",
                    CLASS_NAME, achievement.achievementKey());
            return;
        }

        unlockAchievementUseCase.unlockAchievement(
                gameId,
                achievement.achievementKey(),
                achievement.playerId()
        );
    }

    /**
     * Processes a CUMULATIVE achievement.
     * <p>
     * Updates progress if present, otherwise skips.
     *
     * @param gameId      The game ID
     * @param achievement The achievement data
     */
    private void processCumulativeAchievement(GameId gameId, AchievementData achievement) {
        achievement.progress().ifPresentOrElse(
                progress -> updateAchievementProgressUseCase.updateProgress(
                        gameId,
                        achievement.achievementKey(),
                        achievement.playerId(),
                        progress
                ),
                () -> log.debug("[{}] Skipping CUMULATIVE achievement [{}] because progress is missing",
                        CLASS_NAME, achievement.achievementKey())
        );
    }


    /**
     * Send GAME_ENDED event to frontend via WebSocket.
     */
    private void notifyGameEnded(
            GameSession session,
            String outcome,
            Map<String, Object> stats
    ) {
        Map<String, Object> event = new HashMap<>();
        event.put("type", "GAME_ENDED");
        event.put("matchId", session.getGameMatchId().id().toString());
        event.put("gameId", session.getGameId().id().toString());
        event.put("outcome", outcome);
        event.put("stats", stats);

        // Send to game session topic
        String destination = "/topic/game-sessions/" + session.getGameMatchId().id();
        messagingTemplate.convertAndSend(destination, event);

        log.debug("[{}] Sent GAME_ENDED event to {}", CLASS_NAME, destination);
    }

    /**
     * Handle GAME_ERROR messages from Python.
     */
    private void handleGameError(GameMessage message) {
        String matchIdStr = (String) message.getPayload().get("matchId");
        String errorType = (String) message.getPayload().get("error");
        String errorMessage = (String) message.getPayload().get("message");

        log.error("[{}] Game error for match {}: {} - {}",
                CLASS_NAME, matchIdStr, errorType, errorMessage);

        // Update session status
        UUID matchId = UUID.fromString(matchIdStr);
        GameSession session = loadGameSessionPort.loadById(new GameMatchId(matchId))
                .orElseThrow(() -> new IllegalStateException("Session not found: " + matchId));

        session.fail(errorMessage);
        updateGameSessionPort.update(session);

        // Notify frontend
        Map<String, Object> event = new HashMap<>();
        event.put("type", "GAME_ERROR");
        event.put("matchId", matchIdStr);
        event.put("error", errorType);
        event.put("message", errorMessage);

        String destination = "/topic/game-sessions/" + matchIdStr;
        messagingTemplate.convertAndSend(destination, event);
    }
}