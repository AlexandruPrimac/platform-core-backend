package be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.register;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command DTO for registering a game.
 * Includes configuration for the message queues.
 */
public record RegisterGameCommand(
        UUID developerId,
        String name,
        String description,
        String rules,
        String genre,
        String iconUrl,
        BigDecimal price,
        String inboundChannel,
        String outboundChannel,
        Boolean externalAcl,
        String hostUrl
) {}