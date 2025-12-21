package be.kdg.platform.platformcorebackend.player.adapter.in.request;

/**
 * Data transfer object for send friend request.
 */
public record SendFriendRequestDto(
        String name,
        String discriminator
) {
}