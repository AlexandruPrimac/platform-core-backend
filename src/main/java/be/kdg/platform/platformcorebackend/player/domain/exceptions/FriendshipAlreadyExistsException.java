package be.kdg.platform.platformcorebackend.player.domain.exceptions;

/**
 * Exception thrown when friendship already exists error occurs.
 */
public class FriendshipAlreadyExistsException extends RuntimeException {
    public FriendshipAlreadyExistsException(String message) {
        super(message);
    }
}
