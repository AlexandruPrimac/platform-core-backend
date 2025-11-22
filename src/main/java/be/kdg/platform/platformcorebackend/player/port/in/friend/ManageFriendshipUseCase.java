package be.kdg.platform.platformcorebackend.player.port.in.friend;

import be.kdg.platform.platformcorebackend.player.port.in.friend.command.AcceptFriendRequestCommand;
import be.kdg.platform.platformcorebackend.player.port.in.friend.command.DeclineFriendRequestCommand;
import be.kdg.platform.platformcorebackend.player.port.in.friend.command.RemoveFriendCommand;
import be.kdg.platform.platformcorebackend.player.port.in.friend.command.SendFriendRequestCommand;

public interface ManageFriendshipUseCase {

    void sendFriendRequest(SendFriendRequestCommand command);

    void acceptFriendRequest(AcceptFriendRequestCommand command);

    void declineFriendRequest(DeclineFriendRequestCommand command);

    void removeFriend(RemoveFriendCommand command);
}
