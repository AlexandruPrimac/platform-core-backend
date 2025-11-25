package be.kdg.platform.platformcorebackend.player.domain.valueObjects;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.Map;

public record GameSessionResult(
        PlayerId winnerPlayerId,
        Map<String, Object> stats
) {}

