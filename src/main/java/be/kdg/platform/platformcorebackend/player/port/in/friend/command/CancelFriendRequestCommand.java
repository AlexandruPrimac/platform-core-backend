package be.kdg.platform.platformcorebackend.player.port.in.friend.command;

import java.util.UUID;

/**
 * Command for cancel friend request operations.
 */
public record CancelFriendRequestCommand(UUID requesterId, UUID targetId) {
}