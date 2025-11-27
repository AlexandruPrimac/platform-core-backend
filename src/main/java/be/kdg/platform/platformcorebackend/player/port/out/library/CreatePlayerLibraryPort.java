package be.kdg.platform.platformcorebackend.player.port.out.library;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

public interface CreatePlayerLibraryPort {
    void createLibrary(PlayerId playerId);
}