package be.kdg.platform.platformcorebackend.player.adapter.in.request;

/**
 * Request DTO for create player operations.
 */
public record CreatePlayerRequest(
        String name,
        String email,
        String avatarUrl,
        String bio
) { }