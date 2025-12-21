package be.kdg.platform.platformcorebackend.player.port.in.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;

import java.util.List;

/**
 * Use case interface for search players use operations.
 */
public interface SearchPlayersUseCase {
    List<Player> searchPlayers(String query);
}