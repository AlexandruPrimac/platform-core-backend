package be.kdg.platform.platformcorebackend.player.domain.exceptions.friendship;

/**
 * Exception thrown when friendship not found error occurs.
 */
public class FriendshipNotFoundException extends RuntimeException {
    public FriendshipNotFoundException(String message) {
        super(message);
    }
}
