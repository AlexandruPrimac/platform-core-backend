package be.kdg.platform.platformcorebackend.player.domain.enums.gameSession;

import lombok.Getter;

/**
 * Enumeration for game session side.
 */
@Getter
public enum GameSessionSide {

    P1(1, "Player 1"),
    P2(2, "Player 2");

    private final int number;
    private final String displayName;

    GameSessionSide(int number, String displayName) {
        this.number = number;
        this.displayName = displayName;
    }

}
