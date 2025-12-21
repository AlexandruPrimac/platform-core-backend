package be.kdg.platform.platformcorebackend.player.core.achievement;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;
import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.achievement.update.UpdateAchievementProgressUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.CreatePlayerAchievementPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.catalog.LoadAchievementCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.LoadPlayerAchievementPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.UpdatePlayerAchievementPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation for updating progress on cumulative achievements.
 * <p>
 * Tracks player progress toward cumulative achievement targets and automatically
 * unlocks achievements when the target value is reached.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UpdateAchievementProgressUseCaseImpl implements UpdateAchievementProgressUseCase {

    private static final String CLASS_NAME = UpdateAchievementProgressUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadAchievementCatalogPort loadAchievementCatalogPort;
    private final LoadPlayerAchievementPort loadPlayerAchievementPort;
    private final CreatePlayerAchievementPort createPlayerAchievementPort;
    private final UpdatePlayerAchievementPort updatePlayerAchievementPort;

    @Override
    public void updateProgress(GameId gameId, String achievementKey, PlayerId playerId, int progress) {
        log.info("[{}] Updating achievement progress: gameId={}, achievementKey={}, playerId={}, progress={}",
                CLASS_NAME, gameId.id(), achievementKey, playerId.id(), progress);

        AchievementCatalog catalog = loadAchievementCatalogPort.loadAchievement(gameId, achievementKey)
                .orElseThrow(() -> new DomainException(
                        "Achievement not found in catalog: " + achievementKey + " for game: " + gameId.id()
                ));

        if (catalog.getAchievementType() != AchievementType.CUMULATIVE) {
            throw new DomainException(
                    "Cannot update progress on a BINARY achievement. Use unlockAchievement instead. Achievement: " + achievementKey
            );
        }

        if (catalog.getTargetValue() == null || catalog.getTargetValue() <= 0) {
            throw new DomainException(
                    "CUMULATIVE achievement must have a valid target value: " + achievementKey
            );
        }

        PlayerAchievement playerAchievement = loadPlayerAchievementPort
                .loadPlayerAchievement(playerId, gameId, achievementKey)
                .orElseGet(() -> PlayerAchievement.create(playerId, gameId, achievementKey));

        boolean isNew = playerAchievement.getCurrentProgress() == null && !playerAchievement.isUnlocked();

        boolean wasUnlocked = playerAchievement.isUnlocked();
        playerAchievement.updateProgress(progress, catalog.getTargetValue());

        if (isNew) {
            createPlayerAchievementPort.create(playerAchievement);
            log.info("[{}] Achievement progress created: {} - progress: {}/{}",
                    CLASS_NAME, achievementKey, progress, catalog.getTargetValue());
        } else {
            updatePlayerAchievementPort.update(playerAchievement);
            if (!wasUnlocked && playerAchievement.isUnlocked()) {
                log.info("[{}] CUMULATIVE achievement unlocked: {} - progress: {}/{}",
                        CLASS_NAME, achievementKey, progress, catalog.getTargetValue());
            } else {
                log.info("[{}] Achievement progress updated: {} - progress: {}/{}",
                        CLASS_NAME, achievementKey, progress, catalog.getTargetValue());
            }
        }
    }
}
