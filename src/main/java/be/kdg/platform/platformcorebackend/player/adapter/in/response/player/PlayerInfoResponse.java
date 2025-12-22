package be.kdg.platform.platformcorebackend.player.adapter.in.response.player;

/**
 * Response DTO for player info operations.
 */
public record PlayerInfoResponse(
        String name,
        String discriminator,
        String email,
        String avatarUrl,
        String bio
) {
}
