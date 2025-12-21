package be.kdg.platform.platformcorebackend.gameRegistry.domain.enums;

/**
 * Represents the type of achievement.
 *
 * <ul>
 *     <li>{@link #BINARY} - An achievement that is either completed or not completed.</li>
 *     <li>{@link #CUMULATIVE} - An achievement that progresses over time toward a target value.</li>
 * </ul>
 */
public enum AchievementType {
    BINARY,
    CUMULATIVE
}