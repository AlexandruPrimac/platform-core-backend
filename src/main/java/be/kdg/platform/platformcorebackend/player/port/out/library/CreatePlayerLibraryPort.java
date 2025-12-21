package be.kdg.platform.platformcorebackend.player.port.out.library;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

/**
 * Port interface for create player library operations.
 */
public interface CreatePlayerLibraryPort {
    void createLibrary(PlayerId playerId);
}