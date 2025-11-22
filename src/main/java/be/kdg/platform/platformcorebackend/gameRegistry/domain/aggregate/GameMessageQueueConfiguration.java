package be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.ids.GameId;
import lombok.Getter;

import java.util.Objects;

/**
 * Aggregate that represents the message-queue channel configuration for a game.
 */
@Getter
public class GameMessageQueueConfiguration {

    private final GameId gameId;
    private String inboundChannel;
    private String outboundChannel;

    private GameMessageQueueConfiguration(GameId gameId,
                                          String inboundChannel,
                                          String outboundChannel) {
        this.gameId = Objects.requireNonNull(gameId, "gameId cannot be null");
        this.inboundChannel = requireNonBlank(inboundChannel, "inboundChannel");
        this.outboundChannel = requireNonBlank(outboundChannel, "outboundChannel");
    }

    public static GameMessageQueueConfiguration create(GameId gameId,
                                                       String inboundChannel,
                                                       String outboundChannel) {
        return new GameMessageQueueConfiguration(gameId, inboundChannel, outboundChannel);
    }

    public void updateChannels(String inboundChannel, String outboundChannel) {
        this.inboundChannel = requireNonBlank(inboundChannel, "inboundChannel");
        this.outboundChannel = requireNonBlank(outboundChannel, "outboundChannel");
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }
        return value.trim();
    }
}