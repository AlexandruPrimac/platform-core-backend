package be.kdg.platform.platformcorebackend.player.domain.aggregate;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerInfo;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import lombok.Getter;

import java.util.Objects;

/**
 * Aggregate for Player
 * <p>
 * Owns player-related state and behavior
 * <p>
 * Other objects (stats, achievements, friendships, library) conceptually belong to or revolve around a player
 */
@Getter
public class Player {

    private final PlayerId id;
    private final PlayerInfo playerInfo;

    /**
     * Constructor for new players
     */
    public Player(PlayerId id,
                  PlayerInfo playerInfo) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.playerInfo = Objects.requireNonNull(playerInfo, "playerInfo cannot be null");
    }
}
