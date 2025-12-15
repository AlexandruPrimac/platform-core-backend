package be.kdg.platform.platformcorebackend.gameRegistry.core.achievement;

import be.kdg.platform.platformcorebackend.common.events.gameRegistry.GameAchievementsCreatedEvent;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.BulkCreateGameAchievementsCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.CreateGameAchievementCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.CreateGameAchievementUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement.CreateGameAchievementPort;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement.LoadGameAchievementPort;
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
 *     <li>Achievements are unique per achievementKey</li>
 *     <li>All bulk-created achievements belong to the same game</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateGameAchievementUseCaseImpl implements CreateGameAchievementUseCase {

    public static final String CLASS_NAME = CreateGameAchievementUseCaseImpl.class.getName();

    private final ApplicationEventPublisher eventPublisher;

    private final CreateGameAchievementPort createPort;
    private final LoadGameAchievementPort loadPort;

    /**
     * Creates a single game achievement.
     *
     * @param command command containing achievement data
     * @return the created {@link GameAchievement}
     * @throws IllegalArgumentException if an achievement with the same key already exists
     */
    @Override
    @Transactional
    public GameAchievement createOne(CreateGameAchievementCommand command) {
        log.info("[{}] Creating single GameAchievement with key [{}] for game [{}]",
                CLASS_NAME,
                command.achievementKey(),
                command.gameId()
        );

        loadPort.loadByKey(command.achievementKey()).ifPresent(existing -> {
            log.warn("[{}] GameAchievement with key [{}] already exists",
                    CLASS_NAME,
                    command.achievementKey()
            );
            throw new IllegalArgumentException(
                    "Achievement key already exists: " + command.achievementKey()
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

        log.info("[{}] Successfully created GameAchievement [{}]",
                CLASS_NAME,
                created.getAchievementKey()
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
     * Creates multiple game achievements in a single operation.
     *
     * All achievements must:
     * <ul>
     *     <li>Belong to the same game</li>
     *     <li>Have a unique achievementKey</li>
     * </ul>
     *
     * @param command bulk creation command
     * @return list of created {@link GameAchievement}
     */
    @Override
    @Transactional
    public List<GameAchievement> createMany(BulkCreateGameAchievementsCommand command) {
        log.info("[{}] Creating [{}] GameAchievements for game [{}]",
                CLASS_NAME,
                command.achievements() != null ? command.achievements().size() : 0,
                command.gameId()
        );

        if (command.achievements() == null || command.achievements().isEmpty()) {
            log.info("[{}] No achievements provided for bulk creation", CLASS_NAME);
            return List.of();
        }

        List<GameAchievement> created = new ArrayList<>();

        for (CreateGameAchievementCommand item : command.achievements()) {

            if (item.gameId() == null || !item.gameId().equals(command.gameId())) {
                log.error("[{}] GameId mismatch in bulk creation. Expected [{}] but found [{}]",
                        CLASS_NAME,
                        command.gameId(),
                        item.gameId()
                );
                throw new IllegalArgumentException(
                        "All achievements must have the same gameId as the bulk request."
                );
            }

            loadPort.loadByKey(item.achievementKey()).ifPresent(existing -> {
                log.warn("[{}] Duplicate GameAchievement key [{}] detected during bulk creation",
                        CLASS_NAME,
                        item.achievementKey()
                );
                throw new IllegalArgumentException(
                        "Achievement key already exists: " + item.achievementKey()
                );
            });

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

            created.add(createPort.create(achievement));
        }

        log.info("[{}] Successfully created [{}] GameAchievements for game [{}]",
                CLASS_NAME,
                created.size(),
                command.gameId()
        );

        eventPublisher.publishEvent(new GameAchievementsCreatedEvent(
                command.gameId().id(),
                created.stream()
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
                CLASS_NAME, command.gameId(), created.size()
        );

        return created;
    }
}
