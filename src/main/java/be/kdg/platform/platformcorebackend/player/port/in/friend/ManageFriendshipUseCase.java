package be.kdg.platform.platformcorebackend.player.port.in.friend;

import be.kdg.platform.platformcorebackend.player.port.in.friend.command.*;

/**
 * Use case interface for manage friendship use operations.
 */
public interface ManageFriendshipUseCase {

    void sendFriendRequest(SendFriendRequestCommand command);

    void acceptFriendRequest(AcceptFriendRequestCommand command);

    void declineFriendRequest(DeclineFriendRequestCommand command);

    void removeFriend(RemoveFriendCommand command);

    void cancelFriendRequest(CancelFriendRequestCommand command);

}
