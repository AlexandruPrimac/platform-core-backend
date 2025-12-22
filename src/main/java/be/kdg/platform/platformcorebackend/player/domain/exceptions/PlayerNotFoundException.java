package be.kdg.platform.platformcorebackend.player.domain.exceptions;

/**
 * Exception thrown when player not found error occurs.
 */
public class PlayerNotFoundException extends RuntimeException {
    public PlayerNotFoundException(String id) {
        super("No player found with id: " + id);
    }
}
