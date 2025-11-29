package be.kdg.platform.platformcorebackend.player.adapter.in.request;

public record SendFriendRequestDto(
        String name,
        String discriminator
) {}