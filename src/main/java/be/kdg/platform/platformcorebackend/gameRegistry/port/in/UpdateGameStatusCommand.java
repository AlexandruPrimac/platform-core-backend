package be.kdg.platform.platformcorebackend.gameRegistry.port.in;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;
import java.util.UUID;

public record UpdateGameStatusCommand(
        UUID gameId,
        GameStatus status
) {}