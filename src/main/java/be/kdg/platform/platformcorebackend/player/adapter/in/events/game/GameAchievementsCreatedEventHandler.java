package be.kdg.platform.platformcorebackend.player.adapter.in.events.game;

import be.kdg.platform.platformcorebackend.common.events.gameRegistry.GameAchievementsCreatedEvent;
import be.kdg.platform.platformcorebackend.player.port.in.achievement.update.UpdateAchievementCatalogCommand;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.catalog.CreateAchievementCatalogPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Event handler for processing game achievement catalog creation events.
 * <p>
 * Listens to GameAchievementsCreatedEvent and synchronizes achievement
 * definitions into the player bounded context's achievement catalog.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GameAchievementsCreatedEventHandler {

    private static final String CLASS_NAME = GameAchievementsCreatedEventHandler.class.getSimpleName();

    /// Ports
    private final CreateAchievementCatalogPort createAchievementCatalogPort;

    /**
     * Handle AFTER_COMMIT to ensure the producing transaction succeeded.
     */
    @EventListener
    @Transactional
    public void on(GameAchievementsCreatedEvent event) {
        log.info("[{}] Handling GameAchievementsCreatedEvent for game [{}] (count=[{}])",
                CLASS_NAME,
                event.gameId(),
                event.achievements().size()
        );

        UpdateAchievementCatalogCommand command = new UpdateAchievementCatalogCommand(
                event.gameId(),
                event.achievements().stream()
                        .map(a -> new UpdateAchievementCatalogCommand.CatalogItem(
                                a.achievementKey(),
                                a.name(),
                                a.description(),
                                a.achievementType(),
                                a.targetValue(),
                                a.iconUrl(),
                                a.points()
                        ))
                        .toList()
        );

        createAchievementCatalogPort.upsert(command);

        log.info("[{}] Upserted achievement_catalog entries for game [{}] (count=[{}])",
                CLASS_NAME,
                event.gameId(),
                event.achievements().size()
        );
    }
}
