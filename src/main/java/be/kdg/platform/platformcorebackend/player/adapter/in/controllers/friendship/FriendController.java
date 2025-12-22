package be.kdg.platform.platformcorebackend.player.adapter.in.controllers.friendship;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.player.PlayerMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.request.player.SendFriendRequest;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.player.FriendRequestResponse;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.player.PlayerResponse;
import be.kdg.platform.platformcorebackend.player.port.in.friend.*;
import be.kdg.platform.platformcorebackend.player.port.in.friend.command.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing player friendships and friend requests.
 * <p>
 * Provides endpoints for sending, accepting, declining friend requests,
 * removing friends, and viewing friends and pending requests.
 */
@RestController
@RequestMapping("/api/players/me/friends")
public class FriendController {

    /// UseCases
    private final ManageFriendshipUseCase manageFriendshipUseCase;
    private final GetFriendsUseCase getFriendsUseCase;

    /// Mappers
    private final PlayerMapper playerMapper;

    public FriendController(ManageFriendshipUseCase manageFriendshipUseCase,
                            GetFriendsUseCase getFriendsUseCase,
                            PlayerMapper playerMapper) {
        this.manageFriendshipUseCase = manageFriendshipUseCase;
        this.getFriendsUseCase = getFriendsUseCase;
        this.playerMapper = playerMapper;
    }

    @PostMapping("/request")
    public void sendFriendRequest(@AuthenticationPrincipal Jwt jwt,
                                  @RequestBody SendFriendRequest request) {
        UUID requesterId = UUID.fromString(jwt.getSubject());
        manageFriendshipUseCase.sendFriendRequest(
                new SendFriendRequestCommand(
                        requesterId,
                        request.name(),
                        request.discriminator()
                )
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

    @GetMapping
    public List<PlayerResponse> getFriends(@AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        return getFriendsUseCase.getFriends(playerId).stream()
                .map(playerMapper::toPlayerResponse)
                .toList();
    }

    @GetMapping("/requests")
    public List<FriendRequestResponse> getPendingRequests(@AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        return getFriendsUseCase.getPendingRequests(playerId).stream()
                .map(f -> new FriendRequestResponse(f.getRequesterId().id(), f.getCreatedAt()))
                .toList();
    }

    @GetMapping("/sent")
    public List<FriendRequestResponse> getSentRequests(@AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        return getFriendsUseCase.getSentRequests(playerId).stream()
                .map(f -> new FriendRequestResponse(f.getAddresseeId().id(), f.getCreatedAt()))
                .toList();
    }

    @PostMapping("/cancel/{targetId}")
    public void cancelRequest(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID targetId) {
        UUID requesterId = UUID.fromString(jwt.getSubject());
        manageFriendshipUseCase.cancelFriendRequest(
                new CancelFriendRequestCommand(requesterId, targetId)
        );
    }
}