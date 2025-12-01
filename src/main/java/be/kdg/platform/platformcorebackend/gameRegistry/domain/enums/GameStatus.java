package be.kdg.platform.platformcorebackend.gameRegistry.domain.enums;

/**
 * Represents the lifecycle status of a game on the platform.
 *
 * <ul>
 * <li>{@link #ACTIVE} - The game is playable and visible in the store.</li>
 * <li>{@link #DISABLED} - The game is hidden and cannot be started.</li>
 * <li>{@link #MAINTENANCE} - The game is visible but temporarily unplayable.</li>
 * </ul>
 */
public enum GameStatus {
    ACTIVE,
    DISABLED,
    MAINTENANCE
}