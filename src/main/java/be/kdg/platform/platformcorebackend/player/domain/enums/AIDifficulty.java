package be.kdg.platform.platformcorebackend.player.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enumeration for ai difficulty.
 */
@Getter
@AllArgsConstructor
public enum AIDifficulty {
    NON(0),
    EASY(1),
    MEDIUM(3),
    HARD(6),
    VERY_HARD(8);

    private final int value;
}
