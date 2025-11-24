package be.kdg.platform.platformcorebackend.player.port.in.friend.command;
import java.util.UUID;
public record CancelFriendRequestCommand(UUID requesterId, UUID targetId) { }