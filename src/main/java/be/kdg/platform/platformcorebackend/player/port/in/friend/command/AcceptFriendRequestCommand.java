package be.kdg.platform.platformcorebackend.player.port.in.friend.command;

import java.util.UUID;

/**
 * Command for accept friend request operations.
 */
public record AcceptFriendRequestCommand(
        UUID accepterId,
        UUID senderId
) {
}
