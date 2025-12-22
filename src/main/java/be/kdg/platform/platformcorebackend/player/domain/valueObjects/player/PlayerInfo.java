package be.kdg.platform.platformcorebackend.player.domain.valueObjects.player;

import java.util.Objects;

/**
 * Value object representing basic player information.
 *
 * <p>{@code PlayerInfo} is immutable and validated upon creation.
 * It ensures that essential attributes such as the player's name,
 * discriminator (e.g., Discord-style #1234), and email are always
 * present and non-empty. Optional information such as avatar URL
 * and bio may be null or blank.</p>
 */
public record PlayerInfo(
        String name,
        String discriminator,
        String email,
        String avatarUrl,
        String bio
) {

    public PlayerInfo {
        Objects.requireNonNull(name, "name cannot be null");
        Objects.requireNonNull(discriminator, "discriminator cannot be null");
        Objects.requireNonNull(email, "email cannot be null");

        if (name.isBlank()) {
            throw new IllegalArgumentException("name cannot be blank");
        }
        if (discriminator.isBlank()) {
            throw new IllegalArgumentException("discriminator cannot be blank");
        }
        if (email.isBlank()) {
            throw new IllegalArgumentException("email cannot be blank");
        }
    }
}
