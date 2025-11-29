package be.kdg.platform.platformcorebackend.player.port.out.library;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.Optional;

public interface LoadPlayerLibraryPort {
    Optional<PlayerGameLibrary> loadLibrary(PlayerId playerId);
}