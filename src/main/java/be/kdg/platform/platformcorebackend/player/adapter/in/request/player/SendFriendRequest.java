package be.kdg.platform.platformcorebackend.player.adapter.in.request.player;

/**
 * Data transfer object for send friend request.
 */
public record SendFriendRequest(
        String name,
        String discriminator
) {
}