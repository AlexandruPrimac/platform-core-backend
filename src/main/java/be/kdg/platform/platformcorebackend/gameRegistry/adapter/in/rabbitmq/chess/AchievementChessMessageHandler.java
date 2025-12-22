package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.rabbitmq.chess;

import be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.ChessMessageHandler;
import be.kdg.platform.platformcorebackend.common.adapter.in.rabbitmq.chess.dto.*;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.BulkCreateGameAchievementsCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.CreateGameAchievementCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.CreateGameAchievementUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * GameRegistry bounded context handler for chess game messages.
 * Handles achievement catalog synchronization when chess game registers.
 * <p>
 * This handler is responsible for maintaining the game achievement catalog
 * in the gameRegistry bounded context.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AchievementChessMessageHandler implements ChessMessageHandler {

    private static final Set<String> HANDLED_ROUTING_KEYS = Set.of(
            "game.registered"
    );

    private final CreateGameAchievementUseCase createGameAchievementUseCase;

    @Value("${platform.chess.game-id}")
    private String platformGameId;

    @Override
    public boolean canHandle(String routingKey) {
        return HANDLED_ROUTING_KEYS.contains(routingKey);
    }

    @Override
    public void handleGameRegistered(ChessGameRegisteredMessage message) {
        log.info("Syncing {} achievements from chess game registration",
                message.availableAchievements().size());

        GameId chessGameId = new GameId(UUID.fromString(platformGameId));

        List<CreateGameAchievementCommand> commands = message.availableAchievements().stream()
                .map(achievement -> new CreateGameAchievementCommand(
                        chessGameId,
                        achievement.code(),                    // achievementKey
                        achievement.description(),             // name
                        achievement.description(),             // description (use same)
                        AchievementType.BINARY,               // All chess achievements are binary
                        null,                                 // targetValue not applicable for binary
                        null,                                 // iconUrl - could add default later
                        calculatePoints(achievement.code())   // points based on achievement
                ))
                .toList();

        BulkCreateGameAchievementsCommand bulkCommand = new BulkCreateGameAchievementsCommand(
                chessGameId,
                commands
        );

        try {
            List<GameAchievement> created = createGameAchievementUseCase.createMany(bulkCommand);
            log.info("Successfully synced {} chess achievements", created.size());
        } catch (Exception e) {
            log.error("Failed to sync chess achievements: {}", e.getMessage(), e);
        }
    }

    /**
     * Calculates point values for chess achievements based on difficulty/importance.
     *
     * @param achievementCode The achievement code
     * @return Point value for the achievement
     */
    private Integer calculatePoints(String achievementCode) {
        return switch (achievementCode) {
            case "FIRST_BLOOD" -> 10;
            case "PAWN_POWER" -> 20;
            case "SPEEDY_VICTORY" -> 50;
            case "SPEED_DEMON" -> 30;
            case "WINNER_WINNER_CHICKEN_DINNER" -> 100;
            case "CASTLE_TIME" -> 15;
            case "ROOKIE_MOVE" -> 5;
            case "PAWN_STORM" -> 25;
            default -> {
                log.warn("Unknown chess achievement code: {}, assigning default points", achievementCode);
                yield 10; // default points for unknown achievements
            }
        };
    }
}
