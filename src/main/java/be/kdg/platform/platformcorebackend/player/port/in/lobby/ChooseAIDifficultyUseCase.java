package be.kdg.platform.platformcorebackend.player.port.in.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

/**
 * Use case for allowing the lobby owner to choose the AI difficulty level.
 *
 * <p>
 * This use case is invoked when the owner of an AI-mode lobby selects
 * a difficulty level for the AI opponent.
 * </p>
 */
public interface ChooseAIDifficultyUseCase {
    /**
     * Sets the AI difficulty for the specified lobby.
     *
     * @param lobbyId          the ID of the lobby to update
     * @param playerId         the ID of the player making the request (must be owner)
     * @param difficultyName   the name of the AI difficulty level (e.g., "EASY", "MEDIUM", "HARD")
     * @return the updated {@link Lobby}
     * @throws IllegalArgumentException if the lobby does not exist or difficulty is invalid
     * @throws IllegalStateException    if a non-owner attempts to change the difficulty
     */
    Lobby chooseDifficulty(LobbyId lobbyId, PlayerId playerId, String difficultyName);
}
