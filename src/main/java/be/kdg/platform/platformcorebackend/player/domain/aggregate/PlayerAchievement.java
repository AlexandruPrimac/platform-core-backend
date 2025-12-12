package be.kdg.platform.platformcorebackend.player.domain.aggregate;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

/**
 * Domain aggregate representing a player's progress on an achievement.
 */
@Slf4j
@Getter
public class PlayerAchievement {

    public static final String CLASS_NAME = PlayerAchievement.class.getName();

    private final PlayerId playerId;
    private final GameId gameId;
    private final String achievementKey;

    private Integer currentProgress;  // NULL for BINARY achievements
    private Instant completedAt;
    private boolean unlocked;

    private PlayerAchievement(
            PlayerId playerId,
            GameId gameId,
            String achievementKey
    ) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.achievementKey = achievementKey;
        this.currentProgress = null;
        this.completedAt = null;
        this.unlocked = false;
    }

    public static PlayerAchievement create(PlayerId playerId, GameId gameId, String achievementKey) {
        if (playerId == null) {
            throw new DomainException(CLASS_NAME + ": PlayerId cannot be null");
        }
        if (gameId == null) {
            throw new DomainException(CLASS_NAME + ": GameId cannot be null");
        }
        if (achievementKey == null || achievementKey.isBlank()) {
            throw new DomainException(CLASS_NAME + ": AchievementKey cannot be null or blank");
        }
        return new PlayerAchievement(playerId, gameId, achievementKey);
    }

    /**
     * Unlocks a BINARY achievement.
     */
    public void unlock() {
        if (this.unlocked) {
            log.debug("[{}] Achievement already unlocked: {}", CLASS_NAME, achievementKey);
            return;
        }

        this.unlocked = true;
        this.completedAt = Instant.now();
        this.currentProgress = null; // Binary achievements don't have progress

        log.info("[{}] Achievement unlocked for player {} in game {}: {}",
                CLASS_NAME, playerId.id(), gameId.id(), achievementKey);
    }

    /**
     * Updates progress for a CUMULATIVE achievement.
     * Automatically unlocks if target is reached.
     *
     * @param newProgress The new progress value
     * @param targetValue The target value to complete the achievement
     */
    public void updateProgress(int newProgress, int targetValue) {
        if (this.unlocked) {
            log.debug("[{}] Achievement already unlocked, ignoring progress update: {}", CLASS_NAME, achievementKey);
            return;
        }

        if (newProgress < 0) {
            throw new DomainException(CLASS_NAME + ": Progress cannot be negative");
        }

        this.currentProgress = newProgress;

        // Check if target reached
        if (newProgress >= targetValue) {
            this.unlocked = true;
            this.completedAt = Instant.now();
            log.info("[{}] CUMULATIVE achievement unlocked for player {} in game {}: {} ({}/{})",
                    CLASS_NAME, playerId.id(), gameId.id(), achievementKey, newProgress, targetValue);
        } else {
            log.debug("[{}] Progress updated for player {} in game {}: {} ({}/{})",
                    CLASS_NAME, playerId.id(), gameId.id(), achievementKey, newProgress, targetValue);
        }
    }

    /**
     * Increments progress by a specified amount.
     *
     * @param increment Amount to add to current progress
     * @param targetValue The target value to complete the achievement
     */
    public void incrementProgress(int increment, int targetValue) {
        int newProgress = (this.currentProgress != null ? this.currentProgress : 0) + increment;
        updateProgress(newProgress, targetValue);
    }

    // For JPA reconstruction
    public PlayerAchievement(
            PlayerId playerId,
            GameId gameId,
            String achievementKey,
            Integer currentProgress,
            Instant completedAt,
            boolean unlocked
    ) {
        this.playerId = playerId;
        this.gameId = gameId;
        this.achievementKey = achievementKey;
        this.currentProgress = currentProgress;
        this.completedAt = completedAt;
        this.unlocked = unlocked;
    }
}
