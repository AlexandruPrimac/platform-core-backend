package be.kdg.platform.platformcorebackend.player.adapter.in.response;

public record PlayerInfoResponse(
        String name,
        String discriminator,
        String email,
        String avatarUrl,
        String bio
) {
}
