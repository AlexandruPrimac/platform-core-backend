package be.kdg.platform.platformcorebackend.player.core.achievement;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;
import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.achievement.UnlockAchievementUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.CreatePlayerAchievementPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.catalog.LoadAchievementCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.LoadPlayerAchievementPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.UpdatePlayerAchievementPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation for unlocking binary achievements for players.
 * <p>
 * Validates achievement type and player progress, then marks the achievement
 * as unlocked in the player's achievement records.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UnlockAchievementUseCaseImpl implements UnlockAchievementUseCase {

    private static final String CLASS_NAME = UnlockAchievementUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadAchievementCatalogPort loadAchievementCatalogPort;
    private final LoadPlayerAchievementPort loadPlayerAchievementPort;
    private final CreatePlayerAchievementPort createPlayerAchievementPort;
    private final UpdatePlayerAchievementPort updatePlayerAchievementPort;

    @Override
    public void unlockAchievement(GameId gameId, String achievementKey, PlayerId playerId) {
        log.info("[{}] Unlocking achievement: gameId={}, achievementKey={}, playerId={}",
                CLASS_NAME, gameId.id(), achievementKey, playerId.id());

        AchievementCatalog catalog = loadAchievementCatalogPort.loadAchievement(gameId, achievementKey)
                .orElseThrow(() -> new DomainException(
                        "Achievement not found in catalog: " + achievementKey + " for game: " + gameId.id()
                ));

        if (catalog.getAchievementType() != AchievementType.BINARY) {
            throw new DomainException(
                    "Cannot unlock a CUMULATIVE achievement. Use updateProgress instead. Achievement: " + achievementKey
            );
        }

        PlayerAchievement playerAchievement = loadPlayerAchievementPort
                .loadPlayerAchievement(playerId, gameId, achievementKey)
                .orElseGet(() -> PlayerAchievement.create(playerId, gameId, achievementKey));

        boolean wasUnlocked = playerAchievement.isUnlocked();
        playerAchievement.unlock();

        if (wasUnlocked) {
            log.debug("[{}] Achievement was already unlocked: {}", CLASS_NAME, achievementKey);
        } else {
            if (playerAchievement.getCompletedAt() != null && !wasUnlocked) {
                createPlayerAchievementPort.create(playerAchievement);
                log.info("[{}] Achievement unlocked successfully: {}", CLASS_NAME, achievementKey);
            } else {
                updatePlayerAchievementPort.update(playerAchievement);
                log.info("[{}] Achievement updated successfully: {}", CLASS_NAME, achievementKey);
            }
        }
    }
}
