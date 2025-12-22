package be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.BulkCreateGameAchievementsCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.CreateGameAchievementCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.CreateGameAchievementUseCase;
import be.kdg.platform.platformcorebackend.player.adapter.in.rabbitmq.chess.game.ChessGameRegisteredMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Synchronizes chess game achievements to platform's achievement catalog.
 * Listens to game.registered message and automatically creates achievements.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChessAchievementSyncService {

    private final CreateGameAchievementUseCase createGameAchievementUseCase;

    @Value("${platform.chess.game-id}")
    private String platformGameId;

    /**
     * Syncs achievements from chess game registration message.
     *
     * @param message Chess game registered message containing achievement definitions
     */
    public void syncAchievements(ChessGameRegisteredMessage message) {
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
            // For V1, just log the error. Future: implement retry logic or alerting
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
