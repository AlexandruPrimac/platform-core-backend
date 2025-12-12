package be.kdg.platform.platformcorebackend.player.core.achievement;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;
import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.achievement.UnlockAchievementUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.CreatePlayerAchievementPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.LoadAchievementCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.LoadPlayerAchievementPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.UpdatePlayerAchievementPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UnlockAchievementUseCaseImpl implements UnlockAchievementUseCase {

    private final LoadAchievementCatalogPort loadAchievementCatalogPort;
    private final LoadPlayerAchievementPort loadPlayerAchievementPort;
    private final CreatePlayerAchievementPort createPlayerAchievementPort;
    private final UpdatePlayerAchievementPort updatePlayerAchievementPort;

    @Override
    public void unlockAchievement(GameId gameId, String achievementKey, PlayerId playerId) {
        log.info("Unlocking achievement: gameId={}, achievementKey={}, playerId={}",
                gameId.id(), achievementKey, playerId.id());

        // 1. Verify achievement exists in catalog
        AchievementCatalog catalog = loadAchievementCatalogPort.loadAchievement(gameId, achievementKey)
                .orElseThrow(() -> new DomainException(
                        "Achievement not found in catalog: " + achievementKey + " for game: " + gameId.id()
                ));

        // 2. Verify it's a BINARY achievement
        if (catalog.getAchievementType() != AchievementType.BINARY) {
            throw new DomainException(
                    "Cannot unlock a CUMULATIVE achievement. Use updateProgress instead. Achievement: " + achievementKey
            );
        }

        // 3. Load or create player achievement
        PlayerAchievement playerAchievement = loadPlayerAchievementPort
                .loadPlayerAchievement(playerId, gameId, achievementKey)
                .orElseGet(() -> PlayerAchievement.create(playerId, gameId, achievementKey));

        // 4. Unlock the achievement
        boolean wasUnlocked = playerAchievement.isUnlocked();
        playerAchievement.unlock();

        // 5. Save to database
        if (wasUnlocked) {
            log.debug("Achievement was already unlocked: {}", achievementKey);
        } else {
            if (playerAchievement.getCompletedAt() != null && !wasUnlocked) {
                // New unlock
                createPlayerAchievementPort.create(playerAchievement);
                log.info("Achievement unlocked successfully: {}", achievementKey);
            } else {
                // Update existing
                updatePlayerAchievementPort.update(playerAchievement);
                log.info("Achievement updated successfully: {}", achievementKey);
            }
        }
    }
}
