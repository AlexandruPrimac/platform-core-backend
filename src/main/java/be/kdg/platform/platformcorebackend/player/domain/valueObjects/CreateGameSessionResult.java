package be.kdg.platform.platformcorebackend.player.domain.valueObjects;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;

public record CreateGameSessionResult(
        GameSession session,
        String launchUrl
) {}
