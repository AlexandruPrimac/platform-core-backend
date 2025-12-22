package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out.achievement;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement.CreateGameAchievementPort;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement.LoadGameAchievementPort;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.achievement.UpdateGameAchievementPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adapter for game achievement jpa persistence.
 */
@Component
@RequiredArgsConstructor
public class GameAchievementJpaAdapter implements
        CreateGameAchievementPort,
        LoadGameAchievementPort,
        UpdateGameAchievementPort {

    private final GameAchievementJpaRepository repository;

    @Override
    public GameAchievement create(GameAchievement achievement) {
        GameAchievementJpaEntity entity = toNewEntity(achievement);
        GameAchievementJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<GameAchievement> loadByGameIdAndKey(GameId gameId, String achievementKey) {
        return repository
                .findByGameIdAndAchievementKey(gameId.id(), achievementKey)
                .map(this::toDomain);
    }

    @Override
    public GameAchievement update(GameAchievement achievement) {
        GameAchievementJpaEntity existing = repository.findByAchievementKey(achievement.getAchievementKey())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cannot update GameAchievement. No existing achievement found for key: " + achievement.getAchievementKey()
                ));

        existing.setGameId(achievement.getGameId().id());
        existing.setName(achievement.getName());
        existing.setDescription(achievement.getDescription());
        existing.setAchievementType(achievement.getAchievementType());
        existing.setTargetValue(achievement.getTargetValue());
        existing.setIconUrl(achievement.getIconUrl());
        existing.setPoints(achievement.getPoints());

        GameAchievementJpaEntity saved = repository.save(existing);
        return toDomain(saved);
    }

    private GameAchievementJpaEntity toNewEntity(GameAchievement a) {
        GameAchievementJpaEntity e = new GameAchievementJpaEntity();
        e.setId(UUID.randomUUID());
        e.setGameId(a.getGameId().id());
        e.setAchievementKey(a.getAchievementKey());
        e.setName(a.getName());
        e.setDescription(a.getDescription());
        e.setAchievementType(a.getAchievementType());
        e.setTargetValue(a.getTargetValue());
        e.setIconUrl(a.getIconUrl());
        e.setPoints(a.getPoints());
        return e;
    }

    private GameAchievement toDomain(GameAchievementJpaEntity e) {
        return new GameAchievement(
                new GameId(e.getGameId()),
                e.getAchievementKey(),
                e.getName(),
                e.getDescription(),
                e.getAchievementType(),
                e.getTargetValue(),
                e.getIconUrl(),
                e.getPoints(),
                true
        );
    }
}
