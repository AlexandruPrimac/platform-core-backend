package be.kdg.platform.platformcorebackend.player.domain.enums;

/**
 * Enumeration for game message type.
 */
public enum GameMessageType {
    GAME_SETUP,
    GAME_STARTED,
    GAME_READY,
    MOVE_PLAYED,
    GAME_ENDED,
    GAME_ERROR,
    GAME_ABORTED,
    ACHIEVEMENT_UNLOCKED,
    TELEMETRY_EVENT,
    HEARTBEAT
}