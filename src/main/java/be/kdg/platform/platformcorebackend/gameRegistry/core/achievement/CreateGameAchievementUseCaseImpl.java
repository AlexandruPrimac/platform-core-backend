package be.kdg.platform.platformcorebackend.gameRegistry.core.achievement;

import be.kdg.platform.platformcorebackend.common.events.gameRegistry.GameAchievementsCreatedEvent;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.BulkCreateGameAchievementsCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.CreateGameAchievementCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.CreateGameAchievementUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement.CreateGameAchievementPort;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement.LoadGameAchievementPort;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement.UpdateGameAchievementPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Application use case responsible for creating game achievements.
 *
 * Supports:
 * <ul>
 *     <li>Creating a single achievement</li>
 *     <li>Bulk creation of multiple achievements for a game</li>
 * </ul>
 *
 * This use case ensures:
 * <ul>
 *     <li>Achievements are unique per (gameId, achievementKey)</li>
 *     <li>All bulk-created achievements belong to the same game</li>
 * </ul>
 *
 * Bulk behavior is idempotent:
 * <ul>
 *     <li>If (gameId, achievementKey) exists -> update</li>
 *     <li>If it does not exist -> create</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateGameAchievementUseCaseImpl implements CreateGameAchievementUseCase {

    private static final String CLASS_NAME = CreateGameAchievementUseCaseImpl.class.getSimpleName();

    /// Ports
    private final CreateGameAchievementPort createPort;
    private final LoadGameAchievementPort loadPort;
    private final UpdateGameAchievementPort updatePort;

    /// Events
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Creates a single game achievement.
     *
     * @param command command containing achievement data
     * @return the created {@link GameAchievement}
     * @throws IllegalArgumentException if an achievement with the same (gameId, key) already exists
     */
    @Override
    @Transactional
    public GameAchievement createOne(CreateGameAchievementCommand command) {
        log.info("[{}] Creating single GameAchievement with key [{}] for game [{}]",
                CLASS_NAME,
                command.achievementKey(),
                command.gameId()
        );

        loadPort.loadByGameIdAndKey(command.gameId(), command.achievementKey()).ifPresent(existing -> {
            log.warn("[{}] GameAchievement with key [{}] already exists for game [{}]",
                    CLASS_NAME,
                    command.achievementKey(),
                    command.gameId()
            );
            throw new IllegalArgumentException(
                    "Achievement key already exists for this game: " + command.achievementKey()
            );
        });

        GameAchievement achievement = GameAchievement.create(
                command.gameId(),
                command.achievementKey(),
                command.name(),
                command.description(),
                command.achievementType(),
                command.targetValue(),
                command.iconUrl(),
                command.points()
        );

        GameAchievement created = createPort.create(achievement);

        log.info("[{}] Successfully created GameAchievement [{}] for game [{}]",
                CLASS_NAME,
                created.getAchievementKey(),
                command.gameId()
        );

        eventPublisher.publishEvent(new GameAchievementsCreatedEvent(
                command.gameId().id(),
                List.of(new GameAchievementsCreatedEvent.AchievementCreatedItem(
                        created.getAchievementKey(),
                        created.getName(),
                        created.getDescription(),
                        created.getAchievementType().name(),
                        created.getTargetValue(),
                        created.getIconUrl(),
                        created.getPoints()
                )),
                Instant.now()
        ));

        log.info("[{}] Published GameAchievementsCreatedEvent for game [{}] (count=[{}])",
                CLASS_NAME, command.gameId(), 1
        );

        return created;
    }

    /**
     * Creates or updates multiple game achievements in a single operation (idempotent upsert).
     *
     * All achievements must:
     * <ul>
     *     <li>Belong to the same game</li>
     * </ul>
     *
     * For each achievement:
     * <ul>
     *     <li>If (gameId, achievementKey) exists -> update</li>
     *     <li>Else -> create</li>
     * </ul>
     *
     * @param command bulk creation command
     * @return list of created/updated {@link GameAchievement}
     */
    @Override
    @Transactional
    public List<GameAchievement> createMany(BulkCreateGameAchievementsCommand command) {
        log.info("[{}] Upserting [{}] GameAchievements for game [{}]",
                CLASS_NAME,
                command.achievements() != null ? command.achievements().size() : 0,
                command.gameId()
        );

        if (command.achievements() == null || command.achievements().isEmpty()) {
            log.info("[{}] No achievements provided for bulk upsert", CLASS_NAME);
            return List.of();
        }

        List<GameAchievement> persisted = new ArrayList<>();

        for (CreateGameAchievementCommand item : command.achievements()) {
            if (item.gameId() == null || !item.gameId().equals(command.gameId())) {
                log.error("[{}] GameId mismatch in bulk upsert. Expected [{}] but found [{}]",
                        CLASS_NAME,
                        command.gameId(),
                        item.gameId()
                );
                throw new IllegalArgumentException(
                        "All achievements must have the same gameId as the bulk request."
                );
            }

            GameAchievement achievement = GameAchievement.create(
                    item.gameId(),
                    item.achievementKey(),
                    item.name(),
                    item.description(),
                    item.achievementType(),
                    item.targetValue(),
                    item.iconUrl(),
                    item.points()
            );

            GameAchievement saved = loadPort.loadByGameIdAndKey(item.gameId(), item.achievementKey())
                    .map(existing -> {
                        log.info("[{}] Updating existing GameAchievement key [{}] for game [{}]",
                                CLASS_NAME,
                                item.achievementKey(),
                                item.gameId()
                        );
                        return updatePort.update(achievement);
                    })
                    .orElseGet(() -> {
                        log.info("[{}] Creating new GameAchievement key [{}] for game [{}]",
                                CLASS_NAME,
                                item.achievementKey(),
                                item.gameId()
                        );
                        return createPort.create(achievement);
                    });

            persisted.add(saved);
        }

        log.info("[{}] Successfully upserted [{}] GameAchievements for game [{}]",
                CLASS_NAME,
                persisted.size(),
                command.gameId()
        );

        eventPublisher.publishEvent(new GameAchievementsCreatedEvent(
                command.gameId().id(),
                persisted.stream()
                        .map(a -> new GameAchievementsCreatedEvent.AchievementCreatedItem(
                                a.getAchievementKey(),
                                a.getName(),
                                a.getDescription(),
                                a.getAchievementType().name(),
                                a.getTargetValue(),
                                a.getIconUrl(),
                                a.getPoints()
                        ))
                        .toList(),
                Instant.now()
        ));

        log.info("[{}] Published GameAchievementsCreatedEvent for game [{}] (count=[{}])",
                CLASS_NAME, command.gameId(), persisted.size()
        );

        return persisted;
    }
}
