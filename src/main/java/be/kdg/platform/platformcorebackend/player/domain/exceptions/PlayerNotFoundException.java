package be.kdg.platform.platformcorebackend.player.domain.exceptions;

public class PlayerNotFoundException extends RuntimeException {
    public PlayerNotFoundException(String id) {
        super("No player found with id: " + id);
    }
}
