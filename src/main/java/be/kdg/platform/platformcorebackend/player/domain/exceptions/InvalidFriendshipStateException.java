package be.kdg.platform.platformcorebackend.player.domain.exceptions;

public class InvalidFriendshipStateException extends RuntimeException {
    public InvalidFriendshipStateException(String message) {
        super(message);
    }
}
