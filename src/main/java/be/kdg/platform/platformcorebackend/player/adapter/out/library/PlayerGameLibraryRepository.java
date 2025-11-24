package be.kdg.platform.platformcorebackend.player.adapter.out.library;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;

import java.util.Optional;

public interface PlayerGameLibraryRepository {

    Optional<PlayerGameLibrary> findByPlayerId(PlayerId playerId);

    PlayerGameLibrary save(PlayerGameLibrary library);
}
