package be.kdg.platform.platformcorebackend.player.core.friend;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Friendship;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.enums.FriendshipStatus;
import be.kdg.platform.platformcorebackend.player.domain.exceptions.FriendshipAlreadyExistsException;
import be.kdg.platform.platformcorebackend.player.domain.exceptions.FriendshipNotFoundException;
import be.kdg.platform.platformcorebackend.player.domain.exceptions.InvalidFriendshipStateException;
import be.kdg.platform.platformcorebackend.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.friend.*;
import be.kdg.platform.platformcorebackend.player.port.in.friend.command.*;
import be.kdg.platform.platformcorebackend.player.port.out.LoadFriendshipPort;
import be.kdg.platform.platformcorebackend.player.port.out.UpdateFriendshipPort;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManageFriendshipUseCaseImpl implements ManageFriendshipUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(ManageFriendshipUseCaseImpl.class);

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

        LOGGER.info("Friend request sent from {} to {} discriminator {}", requester, command.targetName(), command.targetDiscriminator());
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

        LOGGER.info("Friend request accepted between {} and {}", sender, accepter);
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
        LOGGER.info("Friend request declined from {} to {}", sender, decliner);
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
        LOGGER.info("Friendship removed between {} and {}", me, other);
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
        LOGGER.info("Friend request canceled by sender {}", requester);
    }
}