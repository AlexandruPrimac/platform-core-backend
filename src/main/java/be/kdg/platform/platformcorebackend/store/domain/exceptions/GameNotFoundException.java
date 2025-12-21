package be.kdg.platform.platformcorebackend.store.domain.exceptions;

/**
 * Exception thrown when a game cannot be found in the store catalog.
 */
public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(String message) {
        super(message +  " Game not found!");
    }
}
