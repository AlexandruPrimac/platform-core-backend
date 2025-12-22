package be.kdg.platform.platformcorebackend.player.adapter.out.achievement.catalog;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.AchievementCatalogId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.port.in.achievement.update.UpdateAchievementCatalogCommand;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.catalog.CreateAchievementCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.catalog.LoadAchievementCatalogPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
/**
 * Adapter for achievement catalog jpa persistence.
 */

@Repository
@RequiredArgsConstructor
public class AchievementCatalogJpaAdapter implements LoadAchievementCatalogPort, CreateAchievementCatalogPort {

    private static final String CLASS_NAME = AchievementCatalogJpaAdapter.class.getSimpleName();

    private final AchievementCatalogJpaRepository jpaRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<AchievementCatalog> loadAchievement(GameId gameId, String achievementKey) {
        AchievementCatalogId id = new AchievementCatalogId(gameId.id(), achievementKey);
        return jpaRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AchievementCatalog> loadAchievementsForGame(GameId gameId) {
        return jpaRepository.findAllByGameId(gameId.id()).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AchievementCatalog create(AchievementCatalog achievementCatalog) {
        AchievementCatalogJpaEntity entity = toEntity(achievementCatalog);
        AchievementCatalogJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    /**
     * Upserts achievement catalog entries for a game.
     * Natural key is (game_id, achievement_key).
     */
    @Override
    @Transactional
    public List<AchievementCatalog> upsert(UpdateAchievementCatalogCommand command) {
        if (command.achievements() == null || command.achievements().isEmpty()) {
            return List.of();
        }

        GameId gameId = new GameId(command.gameId());

        return command.achievements().stream()
                .map(item -> {
                    AchievementCatalog domain = new AchievementCatalog(
                            gameId,
                            item.achievementKey(),
                            item.name(),
                            item.description(),
                            AchievementType.valueOf(item.achievementType()),
                            item.targetValue(),
                            item.iconUrl(),
                            item.points(),
                            true
                    );

                    AchievementCatalogJpaEntity saved = jpaRepository.save(toEntity(domain));
                    return toDomain(saved);
                })
                .toList();
    }

    private AchievementCatalog toDomain(AchievementCatalogJpaEntity jpa) {
        return new AchievementCatalog(
                new GameId(jpa.getId().getGameId()),
                jpa.getId().getAchievementKey(),
                jpa.getName(),
                jpa.getDescription(),
                jpa.getAchievementType(),
                jpa.getTargetValue(),
                jpa.getIconUrl(),
                jpa.getPoints(),
                true
        );
    }

    private AchievementCatalogJpaEntity toEntity(AchievementCatalog domain) {
        return new AchievementCatalogJpaEntity(
                domain.getGameId().id(),
                domain.getAchievementKey(),
                domain.getName(),
                domain.getDescription(),
                domain.getAchievementType(),
                domain.getTargetValue(),
                domain.getIconUrl(),
                domain.getPoints()
        );
    }
}
