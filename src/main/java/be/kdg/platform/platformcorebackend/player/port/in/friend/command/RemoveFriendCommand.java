package be.kdg.platform.platformcorebackend.player.port.in.friend.command;

import java.util.UUID;

/**
 * Command for remove friend operations.
 */
public record RemoveFriendCommand(
        UUID requesterId,
        UUID friendId
) {
}
