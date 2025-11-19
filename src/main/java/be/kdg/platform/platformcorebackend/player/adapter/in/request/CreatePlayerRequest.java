package be.kdg.platform.platformcorebackend.player.adapter.in.request;

public record CreatePlayerRequest(
        String name,
        String email,
        String avatarUrl,
        String bio
) { }