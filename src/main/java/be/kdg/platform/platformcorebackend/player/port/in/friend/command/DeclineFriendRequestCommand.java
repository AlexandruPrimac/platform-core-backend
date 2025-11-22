package be.kdg.platform.platformcorebackend.player.port.in.friend.command;

import java.util.UUID;

public record DeclineFriendRequestCommand(
        UUID declinerId,
        UUID senderId
) { }
