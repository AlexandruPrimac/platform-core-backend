package be.kdg.platform.platformcorebackend.player.domain.valueObjects.game;

import be.kdg.platform.platformcorebackend.player.domain.enums.GameMessageType;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Generic message envelope used between games and the platform.
 * The "payload" field is a flexible key-value map so different games
 * can send their own data structures.
 */
@Value
@Builder
public class GameMessage {

    private static final String CLASS_NAME = GameMessage.class.getSimpleName();
    UUID gameId;
    UUID playerId;
    GameMessageType type;
    Instant timestamp;
    Map<String, Object> payload;
}