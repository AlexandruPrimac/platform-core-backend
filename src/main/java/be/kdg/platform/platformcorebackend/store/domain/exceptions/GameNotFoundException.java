package be.kdg.platform.platformcorebackend.store.domain.exceptions;

public class GameNotFoundException extends RuntimeException {
    public GameNotFoundException(String message) {
        super("Game not found!");
    }
}
