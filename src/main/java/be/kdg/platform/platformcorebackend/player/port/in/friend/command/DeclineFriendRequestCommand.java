package be.kdg.platform.platformcorebackend.player.port.in.friend.command;

import java.util.UUID;

/**
 * Command for decline friend request operations.
 */
public record DeclineFriendRequestCommand(
        UUID declinerId,
        UUID senderId
) {
}
