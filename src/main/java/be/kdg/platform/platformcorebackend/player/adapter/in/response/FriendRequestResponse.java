package be.kdg.platform.platformcorebackend.player.adapter.in.response;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for friend request operations.
 */
public record FriendRequestResponse(
        UUID requesterId,
        LocalDateTime sentAt
) {
}