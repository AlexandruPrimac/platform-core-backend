package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.port.in.friend.*;
import be.kdg.platform.platformcorebackend.player.port.in.friend.command.AcceptFriendRequestCommand;
import be.kdg.platform.platformcorebackend.player.port.in.friend.command.DeclineFriendRequestCommand;
import be.kdg.platform.platformcorebackend.player.port.in.friend.command.RemoveFriendCommand;
import be.kdg.platform.platformcorebackend.player.port.in.friend.command.SendFriendRequestCommand;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    private final ManageFriendshipUseCase manageFriendshipUseCase;

    public FriendController(ManageFriendshipUseCase manageFriendshipUseCase) {
        this.manageFriendshipUseCase = manageFriendshipUseCase;
    }

    @PostMapping("/request/{targetId}")
    public void sendFriendRequest(@AuthenticationPrincipal Jwt jwt,
                                  @PathVariable UUID targetId) {
        UUID requesterId = UUID.fromString(jwt.getSubject());
        manageFriendshipUseCase.sendFriendRequest(
                new SendFriendRequestCommand(requesterId, targetId)
        );
    }

    @PostMapping("/accept/{senderId}")
    public void acceptFriendRequest(@AuthenticationPrincipal Jwt jwt,
                                    @PathVariable UUID senderId) {
        UUID accepterId = UUID.fromString(jwt.getSubject());
        manageFriendshipUseCase.acceptFriendRequest(
                new AcceptFriendRequestCommand(accepterId, senderId)
        );
    }

    @PostMapping("/decline/{senderId}")
    public void declineFriendRequest(@AuthenticationPrincipal Jwt jwt,
                                     @PathVariable UUID senderId) {
        UUID declinerId = UUID.fromString(jwt.getSubject());
        manageFriendshipUseCase.declineFriendRequest(
                new DeclineFriendRequestCommand(declinerId, senderId)
        );
    }

    @DeleteMapping("/{friendId}")
    public void removeFriend(@AuthenticationPrincipal Jwt jwt,
                             @PathVariable UUID friendId) {
        UUID requesterId = UUID.fromString(jwt.getSubject());
        manageFriendshipUseCase.removeFriend(
                new RemoveFriendCommand(requesterId, friendId)
        );
    }
}
