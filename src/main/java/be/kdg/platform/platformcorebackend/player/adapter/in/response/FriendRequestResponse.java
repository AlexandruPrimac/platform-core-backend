package be.kdg.platform.platformcorebackend.player.adapter.in.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record FriendRequestResponse(
        UUID requesterId,
        LocalDateTime sentAt
) {}