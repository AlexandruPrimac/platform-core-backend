package be.kdg.platform.platformcorebackend.player.adapter.out.achievement.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerAchievementId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.CreatePlayerAchievementPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.LoadPlayerAchievementPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.UpdatePlayerAchievementPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
/**
 * Adapter for player achievement jpa persistence.
 */

@Repository
@RequiredArgsConstructor
public class PlayerAchievementJpaAdapter implements LoadPlayerAchievementPort, UpdatePlayerAchievementPort, CreatePlayerAchievementPort {

    private static final String CLASS_NAME = PlayerAchievementJpaAdapter.class.getSimpleName();

    private final PlayerAchievementJpaRepository jpaRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerAchievement> loadPlayerAchievement(PlayerId playerId, GameId gameId, String achievementKey) {
        PlayerAchievementId id = new PlayerAchievementId(playerId.id(), gameId.id(), achievementKey);
        return jpaRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerAchievement> loadPlayerAchievementsForGame(PlayerId playerId, GameId gameId) {
        return jpaRepository.findAllByPlayerIdAndGameId(playerId.id(), gameId.id()).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PlayerAchievement update(PlayerAchievement playerAchievement) {
        PlayerAchievementJpaEntity entity = toEntity(playerAchievement);
        PlayerAchievementJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    @Transactional
    public PlayerAchievement create(PlayerAchievement playerAchievement) {
        PlayerAchievementJpaEntity entity = toEntity(playerAchievement);
        PlayerAchievementJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    private PlayerAchievement toDomain(PlayerAchievementJpaEntity jpa) {
        return new PlayerAchievement(
                new PlayerId(jpa.getId().getPlayerId()),
                new GameId(jpa.getId().getGameId()),
                jpa.getId().getAchievementKey(),
                jpa.getCurrentProgress(),
                jpa.getCompletedAt(),
                jpa.isUnlocked()
        );
    }

    private PlayerAchievementJpaEntity toEntity(PlayerAchievement domain) {
        return new PlayerAchievementJpaEntity(
                domain.getPlayerId().id(),
                domain.getGameId().id(),
                domain.getAchievementKey(),
                domain.getCurrentProgress(),
                domain.getCompletedAt(),
                domain.isUnlocked()
        );
    }
}
