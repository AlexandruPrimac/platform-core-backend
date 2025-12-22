package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess;

import be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.ChessMessageHandler;
import be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.dto.*;
import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.game.GameEventListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Player bounded context handler for chess game messages.
 * Handles player-related events: game lifecycle, moves, and achievement unlocks.
 * <p>
 * Translates chess-specific messages into platform's internal GameMessage format
 * and forwards to the GameEventListener for processing.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PlayerChessMessageHandler implements ChessMessageHandler {

    private static final String CLASS_NAME = PlayerChessMessageHandler.class.getSimpleName();

    private static final Set<String> HANDLED_ROUTING_KEYS = Set.of(
            "game.created",
            "game.ended",
            "move.made",
            "achievement.acquired"
    );

    private final ChessMessageTranslator translator;
    private final GameEventListener gameEventListener;

    @Override
    public boolean canHandle(String routingKey) {
        return HANDLED_ROUTING_KEYS.contains(routingKey);
    }

    @Override
    public void handleGameCreated(ChessGameCreatedMessage message) {
        translator.translateGameCreated(message).ifPresentOrElse(
                platformMessage -> {
                    log.info("[{}] Translated game.created to GAME_READY for chessGameId={}",
                            CLASS_NAME, message.gameId());
                    gameEventListener.handleGameEvent(platformMessage);
                },
                () -> log.warn("[{}] Failed to translate game.created message", CLASS_NAME)
        );
    }

    @Override
    public void handleGameEnded(ChessGameEndedMessage message) {
        translator.translateGameEnded(message).ifPresentOrElse(
                platformMessage -> {
                    log.info("[{}] Translated game.ended to GAME_ENDED for chessGameId={}, winner={}",
                            CLASS_NAME, message.gameId(), message.winner());
                    gameEventListener.handleGameEvent(platformMessage);
                },
                () -> log.warn("[{}] Failed to translate game.ended message", CLASS_NAME)
        );
    }

    @Override
    public void handleMoveMade(ChessMoveMadeMessage message) {
        translator.translateMoveMade(message).ifPresentOrElse(
                platformMessage -> {
                    log.debug("[{}] Translated move.made to TELEMETRY_EVENT for chessGameId={}, move={}",
                            CLASS_NAME, message.gameId(), message.sanNotation());
                    gameEventListener.handleGameEvent(platformMessage);
                },
                () -> log.warn("[{}] Failed to translate move.made message", CLASS_NAME)
        );
    }

    @Override
    public void handleAchievementAcquired(ChessAchievementAcquiredMessage message) {
        translator.translateAchievementAcquired(message).ifPresentOrElse(
                platformMessage -> {
                    log.info("[{}] Translated achievement.acquired to ACHIEVEMENT_UNLOCKED: achievement={}, player={}",
                            CLASS_NAME, message.achievementType(), message.playerName());
                    gameEventListener.handleGameEvent(platformMessage);
                },
                () -> log.debug("[{}] Skipped achievement.acquired message (missing/invalid playerId)", CLASS_NAME)
        );
    }
}
