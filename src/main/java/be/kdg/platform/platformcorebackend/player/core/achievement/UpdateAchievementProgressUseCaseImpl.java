package be.kdg.platform.platformcorebackend.player.core.achievement;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;
import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.achievement.UpdateAchievementProgressUseCase;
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
public class UpdateAchievementProgressUseCaseImpl implements UpdateAchievementProgressUseCase {

    private final LoadAchievementCatalogPort loadAchievementCatalogPort;
    private final LoadPlayerAchievementPort loadPlayerAchievementPort;
    private final CreatePlayerAchievementPort createPlayerAchievementPort;
    private final UpdatePlayerAchievementPort updatePlayerAchievementPort;

    @Override
    public void updateProgress(GameId gameId, String achievementKey, PlayerId playerId, int progress) {
        log.info("Updating achievement progress: gameId={}, achievementKey={}, playerId={}, progress={}",
                gameId.id(), achievementKey, playerId.id(), progress);

        // 1. Verify achievement exists in catalog
        AchievementCatalog catalog = loadAchievementCatalogPort.loadAchievement(gameId, achievementKey)
                .orElseThrow(() -> new DomainException(
                        "Achievement not found in catalog: " + achievementKey + " for game: " + gameId.id()
                ));

        // 2. Verify it's a CUMULATIVE achievement
        if (catalog.getAchievementType() != AchievementType.CUMULATIVE) {
            throw new DomainException(
                    "Cannot update progress on a BINARY achievement. Use unlockAchievement instead. Achievement: " + achievementKey
            );
        }

        // 3. Verify target value exists
        if (catalog.getTargetValue() == null || catalog.getTargetValue() <= 0) {
            throw new DomainException(
                    "CUMULATIVE achievement must have a valid target value: " + achievementKey
            );
        }

        // 4. Load or create player achievement
        PlayerAchievement playerAchievement = loadPlayerAchievementPort
                .loadPlayerAchievement(playerId, gameId, achievementKey)
                .orElseGet(() -> PlayerAchievement.create(playerId, gameId, achievementKey));

        // 5. Check if this is a new record
        boolean isNew = playerAchievement.getCurrentProgress() == null && !playerAchievement.isUnlocked();

        // 6. Update progress
        boolean wasUnlocked = playerAchievement.isUnlocked();
        playerAchievement.updateProgress(progress, catalog.getTargetValue());

        // 7. Save to database
        if (isNew) {
            createPlayerAchievementPort.create(playerAchievement);
            log.info("Achievement progress created: {} - progress: {}/{}",
                    achievementKey, progress, catalog.getTargetValue());
        } else {
            updatePlayerAchievementPort.update(playerAchievement);
            if (!wasUnlocked && playerAchievement.isUnlocked()) {
                log.info("CUMULATIVE achievement unlocked: {} - progress: {}/{}",
                        achievementKey, progress, catalog.getTargetValue());
            } else {
                log.info("Achievement progress updated: {} - progress: {}/{}",
                        achievementKey, progress, catalog.getTargetValue());
            }
        }
    }
}
