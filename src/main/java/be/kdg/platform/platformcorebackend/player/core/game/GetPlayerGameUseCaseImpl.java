package be.kdg.platform.platformcorebackend.player.core.game;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGameView;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class GetPlayerGameUseCaseImpl implements GetPlayerGameUseCase {

    private final LoadPlayerLibraryPort loadPlayerLibraryPort;
    private final LoadGameCatalogPort loadGameCatalogPort;

    @Override
    public PlayerGameView getPlayerGame(PlayerId playerId, GameId gameId) {

        log.debug("[GetPlayerGameUseCase] Loading library for player {}", playerId.id());

        PlayerGameLibrary library = loadPlayerLibraryPort.loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[GetPlayerGameUseCase] No library found for player {}", playerId.id());
                    return new DomainException("No library found for player: " + playerId.id());
                });

        log.debug("[GetPlayerGameUseCase] Loaded library with {} entries for player {}",
                library.getEntries().size(), playerId.id());

        LibraryEntry entry = library.getEntries().get(gameId);

        if (entry == null) {
            log.debug("[GetPlayerGameUseCase] Game {} not found in library of player {}",
                    gameId.id(), playerId.id());
            throw new DomainException(
                    "Game " + gameId.id() + " not found in library for player: " + playerId.id()
            );
        }

        if (!entry.isOwned()) {
            log.debug("[GetPlayerGameUseCase] Game {} exists in library but is not owned by player {}",
                    gameId.id(), playerId.id());
            throw new DomainException(
                    "Game " + gameId.id() + " is not owned by player: " + playerId.id()
            );
        }

        return toView(gameId, entry);
    }

    private PlayerGameView toView(GameId gameId, LibraryEntry entry) {

        log.debug("[GetPlayerGameUseCase] Loading catalog entry for game {}", gameId.id());

        be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameCatalogEntry catalogEntry =
                loadGameCatalogPort.findById(gameId)
                        .orElseThrow(() -> {
                            log.debug("[GetPlayerGameUseCase] Game {} not found in catalog",
                                    gameId.id());
                            return new DomainException("Game not found in catalog: " + gameId.id());
                        });

        log.debug("[GetPlayerGameUseCase] Successfully found game {} ({}) in catalog",
                gameId.id(), catalogEntry.name());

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
