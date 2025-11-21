package be.kdg.platform.platformcorebackend.player.port.out.library;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;

public interface UpdatePlayerLibraryPort {
    PlayerGameLibrary updateLibrary(PlayerGameLibrary library);
}

