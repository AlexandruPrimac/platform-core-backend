package be.kdg.platform.platformcorebackend.player.core.game;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.entities.LibraryEntry;
import be.kdg.platform.platformcorebackend.player.port.in.game.GetPlayerGameUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation for retrieving a single game from a player's library.
 * <p>
 * Validates that the player owns the game and enriches it with catalog information.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetPlayerGameUseCaseImpl implements GetPlayerGameUseCase {

    private static final String CLASS_NAME = GetPlayerGameUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadPlayerLibraryPort loadPlayerLibraryPort;
    private final LoadGameCatalogPort loadGameCatalogPort;

    @Override
    public PlayerGameView getPlayerGame(PlayerId playerId, GameId gameId) {

        log.debug("[{}] Loading library for player {}", CLASS_NAME, playerId.id());

        PlayerGameLibrary library = loadPlayerLibraryPort.loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[{}] No library found for player {}", CLASS_NAME, playerId.id());
                    return new DomainException("No library found for player: " + playerId.id());
                });

        log.debug("[{}] Loaded library with {} entries for player {}",
                CLASS_NAME, library.getEntries().size(), playerId.id());

        LibraryEntry entry = library.getEntries().get(gameId);

        if (entry == null) {
            log.debug("[{}] Game {} not found in library of player {}",
                    CLASS_NAME, gameId.id(), playerId.id());
            throw new DomainException(
                    "Game " + gameId.id() + " not found in library for player: " + playerId.id()
            );
        }

        if (!entry.isOwned()) {
            log.debug("[{}] Game {} exists in library but is not owned by player {}",
                    CLASS_NAME, gameId.id(), playerId.id());
            throw new DomainException(
                    "Game " + gameId.id() + " is not owned by player: " + playerId.id()
            );
        }

        return toView(gameId, entry);
    }

    private PlayerGameView toView(GameId gameId, LibraryEntry entry) {

        log.debug("[{}] Loading catalog entry for game {}", CLASS_NAME, gameId.id());

        GameCatalogEntry catalogEntry =
                loadGameCatalogPort.findById(gameId)
                        .orElseThrow(() -> {
                            log.debug("[{}] Game {} not found in catalog",
                                    CLASS_NAME, gameId.id());
                            return new DomainException("Game not found in catalog: " + gameId.id());
                        });

        log.debug("[{}] Successfully found game {} ({}) in catalog",
                CLASS_NAME, gameId.id(), catalogEntry.name());

        return new PlayerGameView(
                gameId,
                catalogEntry.name(),
                catalogEntry.description(),
                catalogEntry.iconUrl(),
                entry.isFavourite(),
                entry.getPurchasedAt(),
                catalogEntry.externalAcl()
        );
    }
}
