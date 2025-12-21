package be.kdg.platform.platformcorebackend.player.adapter.in.request.player;

/**
 * Request DTO for create player operations.
 */
public record CreatePlayerRequest(
        String name,
        String email,
        String avatarUrl,
        String bio
) { }