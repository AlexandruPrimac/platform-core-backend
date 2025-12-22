package be.kdg.platform.platformcorebackend.player.domain.exceptions.friendship;

/**
 * Exception thrown when invalid friendship state error occurs.
 */
public class InvalidFriendshipStateException extends RuntimeException {
    public InvalidFriendshipStateException(String message) {
        super(message);
    }
}
