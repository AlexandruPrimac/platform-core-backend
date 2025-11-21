package be.kdg.platform.platformcorebackend.player.port.in.friend.command;

import java.util.UUID;

public record AcceptFriendRequestCommand(
        UUID accepterId,
        UUID senderId
) { }
