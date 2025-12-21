package be.kdg.platform.platformcorebackend.player.core.friend;

import be.kdg.platform.platformcorebackend.player.domain.entities.Friendship;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.enums.FriendshipStatus;
import be.kdg.platform.platformcorebackend.player.domain.exceptions.friendship.FriendshipAlreadyExistsException;
import be.kdg.platform.platformcorebackend.player.domain.exceptions.friendship.FriendshipNotFoundException;
import be.kdg.platform.platformcorebackend.player.domain.exceptions.friendship.InvalidFriendshipStateException;
import be.kdg.platform.platformcorebackend.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.friend.ManageFriendshipUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.friend.command.*;
import be.kdg.platform.platformcorebackend.player.port.out.friend.LoadFriendshipPort;
import be.kdg.platform.platformcorebackend.player.port.out.friend.UpdateFriendshipPort;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case implementation for managing friendships between players.
 * <p>
 * Handles sending, accepting, declining, and removing friend requests,
 * enforcing business rules around friendship states and permissions.
 */
@Slf4j
@Service
public class ManageFriendshipUseCaseImpl implements ManageFriendshipUseCase {

    private static final String CLASS_NAME = ManageFriendshipUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadFriendshipPort loadFriendshipPort;
    private final LoadPlayerPort loadPlayerPort;
    private final UpdateFriendshipPort updateFriendshipPort;

    public ManageFriendshipUseCaseImpl(LoadFriendshipPort loadFriendshipPort,
                                       LoadPlayerPort loadPlayerPort,
                                       UpdateFriendshipPort updateFriendshipPort) {
        this.loadFriendshipPort = loadFriendshipPort;
        this.loadPlayerPort = loadPlayerPort;
        this.updateFriendshipPort = updateFriendshipPort;
    }

    @Override
    @Transactional
    public void sendFriendRequest(SendFriendRequestCommand command) {
        PlayerId requester = new PlayerId(command.requesterId());

        Player targetPlayer = loadPlayerPort.findByDisplayNameAndDiscriminator(command.targetName(), command.targetDiscriminator())
                .orElseThrow(() -> new PlayerNotFoundException(
                        command.targetName() + " " + command.targetDiscriminator()
                ));

        PlayerId target = targetPlayer.getId();


        if (requester.equals(target)) {
            throw new InvalidFriendshipStateException("Cannot send a friend request to yourself.");
        }


        if (loadFriendshipPort.findFriendshipBetween(requester, target).isPresent()) {
            throw new FriendshipAlreadyExistsException("Friendship or request already exists.");
        }


        Friendship friendship = Friendship.pending(requester, target);
        updateFriendshipPort.save(friendship);

        log.info("[{}] Friend request sent from {} to {} discriminator {}", CLASS_NAME, requester, command.targetName(), command.targetDiscriminator());
    }

    @Override
    @Transactional
    public void acceptFriendRequest(AcceptFriendRequestCommand command) {
        PlayerId accepter = new PlayerId(command.accepterId());
        PlayerId sender = new PlayerId(command.senderId());

        Friendship friendship = loadFriendshipPort.findFriendshipBetween(sender, accepter)
                .orElseThrow(() -> new FriendshipNotFoundException("Friend request not found."));

        if (!friendship.getAddresseeId().equals(accepter)) {
            throw new InvalidFriendshipStateException("Only the addressee can accept the request.");
        }

        friendship.accept();
        updateFriendshipPort.save(friendship);

        log.info("[{}] Friend request accepted between {} and {}", CLASS_NAME, sender, accepter);
    }

    @Override
    @Transactional
    public void declineFriendRequest(DeclineFriendRequestCommand command) {
        PlayerId decliner = new PlayerId(command.declinerId());
        PlayerId sender = new PlayerId(command.senderId());

        Friendship friendship = loadFriendshipPort.findFriendshipBetween(sender, decliner)
                .orElseThrow(() -> new FriendshipNotFoundException("Friend request not found."));

        if (!friendship.getAddresseeId().equals(decliner)) {
            throw new InvalidFriendshipStateException("Only the addressee can decline the request.");
        }

        updateFriendshipPort.delete(friendship);
        log.info("[{}] Friend request declined from {} to {}", CLASS_NAME, sender, decliner);
    }

    @Override
    @Transactional
    public void removeFriend(RemoveFriendCommand command) {
        PlayerId me = new PlayerId(command.requesterId());
        PlayerId other = new PlayerId(command.friendId());

        Friendship friendship = loadFriendshipPort.findFriendshipBetween(me, other)
                .orElseThrow(() -> new FriendshipNotFoundException("Friendship not found."));

        if (friendship.getStatus() != FriendshipStatus.ACCEPTED) {
            throw new InvalidFriendshipStateException("Only accepted friendships can be removed.");
        }

        updateFriendshipPort.delete(friendship);
        log.info("[{}] Friendship removed between {} and {}", CLASS_NAME, me, other);
    }

    @Override
    @Transactional
    public void cancelFriendRequest(CancelFriendRequestCommand command) {
        PlayerId requester = new PlayerId(command.requesterId());
        PlayerId target = new PlayerId(command.targetId());

        Friendship friendship = loadFriendshipPort.findFriendshipBetween(requester, target)
                .orElseThrow(() -> new FriendshipNotFoundException("Request not found."));

        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new InvalidFriendshipStateException("Cannot cancel a non-pending request.");
        }
        if (!friendship.getRequesterId().equals(requester)) {
            throw new InvalidFriendshipStateException("You can only cancel requests you sent.");
        }

        updateFriendshipPort.delete(friendship);
        log.info("[{}] Friend request canceled by sender {}", CLASS_NAME, requester);
    }
}