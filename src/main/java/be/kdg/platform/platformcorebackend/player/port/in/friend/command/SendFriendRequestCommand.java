package be.kdg.platform.platformcorebackend.player.port.in.friend.command;

import java.util.UUID;

/**
 * Command for send friend request operations.
 */
public record SendFriendRequestCommand(
        UUID requesterId,
        String targetName,
        String targetDiscriminator
) {
}