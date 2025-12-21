package be.kdg.platform.platformcorebackend.player.port.out.library;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;

/**
 * Port interface for update player library operations.
 */
public interface UpdatePlayerLibraryPort {
    PlayerGameLibrary updateLibrary(PlayerGameLibrary library);
}

