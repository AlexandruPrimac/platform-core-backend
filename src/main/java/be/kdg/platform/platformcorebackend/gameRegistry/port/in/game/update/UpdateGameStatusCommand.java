package be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.update;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;
import java.util.UUID;

/**
 * Command object carrying the data required to update a game's status.
 *
 * @param gameId the raw UUID of the game to update
 * @param status the desired target {@link GameStatus}
 */
public record UpdateGameStatusCommand(
        UUID gameId,
        GameStatus status
) {}