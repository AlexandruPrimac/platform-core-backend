package be.kdg.platform.platformcorebackend.player.domain.aggregate;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerInfo;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.Getter;

import java.util.Objects;

/**
 * Aggregate for Player
 */
@Getter
public class Player {

    private final PlayerId id;
    private final PlayerInfo playerInfo;
    //To-Do
    //List of games
    //List of friends
    //list of requests
    //private final List<DomainEvent> domainEvents = new ArrayList<>();


    /**
     * Constructor for new players
     */
    public Player(PlayerId id,
                  PlayerInfo playerInfo) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.playerInfo = Objects.requireNonNull(playerInfo, "playerInfo cannot be null");
    }

    /**
     * For Jpa Adapter
     */
//    public Player(PlayerId id,
//                  PlayerInfo playerInfo) {
//        this.id = id;
//        this.playerInfo = playerInfo;
//    }

}
