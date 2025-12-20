package be.kdg.platform.platformcorebackend.player.core.game;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGameView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGamesView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.entities.LibraryEntry;
import be.kdg.platform.platformcorebackend.player.port.in.game.GetPlayerGamesUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetPlayerGamesUseCaseImpl implements GetPlayerGamesUseCase {

    private final LoadPlayerLibraryPort loadPlayerLibraryPort;
    private final LoadGameCatalogPort loadGameCatalogPort;

    @Override
    public PlayerGamesView getPlayerGames(PlayerId playerId) {

        log.debug("[ViewPlayerGamesUseCase] Loading library for player {}", playerId.id());

        PlayerGameLibrary library = loadPlayerLibraryPort.loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[ViewPlayerGamesUseCase] No library found for player {}", playerId.id());
                    return new DomainException("No library found for player: " + playerId.id());
                });

        log.debug("[ViewPlayerGamesUseCase] Loaded library for player {} containing {} entries",
                playerId.id(), library.getEntries().size());

        List<PlayerGameView> gameViews = library.getEntries()
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue().isOwned())
                .map(entry -> toView(entry.getKey(), entry.getValue()))
                .toList();

        log.debug("[ViewPlayerGamesUseCase] Returning {} owned games for player {}",
                gameViews.size(), playerId.id());

        return new PlayerGamesView(gameViews);
    }

    private PlayerGameView toView(GameId gameId, LibraryEntry entry) {

        log.debug("[ViewPlayerGamesUseCase] Loading catalog entry for game {}", gameId.id());

        be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameCatalogEntry catalogEntry =
                loadGameCatalogPort.findById(gameId)
                        .orElseThrow(() -> {
                            log.debug("[ViewPlayerGamesUseCase] Game {} not found in catalog", gameId.id());
                            return new DomainException("Game not found in catalog: " + gameId.id());
                        });

        log.debug("[ViewPlayerGamesUseCase] Successfully found game {} ({}) in catalog",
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
