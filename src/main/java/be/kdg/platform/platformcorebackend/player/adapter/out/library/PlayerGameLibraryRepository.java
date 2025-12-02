package be.kdg.platform.platformcorebackend.player.adapter.out.library;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlayerGameLibraryRepository {

    Optional<PlayerGameLibrary> findByPlayerId(PlayerId playerId);

    PlayerGameLibrary save(PlayerGameLibrary library);
}
