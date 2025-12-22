package be.kdg.platform.platformcorebackend.player.core.game;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGamesView;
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

/**
 * Use case implementation for retrieving all games owned by a player.
 * <p>
 * Loads the player's library, filters for owned games, and enriches
 * each entry with catalog information to produce a complete game view.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetPlayerGamesUseCaseImpl implements GetPlayerGamesUseCase {

    private static final String CLASS_NAME = GetPlayerGamesUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadPlayerLibraryPort loadPlayerLibraryPort;
    private final LoadGameCatalogPort loadGameCatalogPort;

    @Override
    public PlayerGamesView getPlayerGames(PlayerId playerId) {

        log.debug("[{}] Loading library for player {}", CLASS_NAME, playerId.id());

        PlayerGameLibrary library = loadPlayerLibraryPort.loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[{}] No library found for player {}", CLASS_NAME, playerId.id());
                    return new DomainException("No library found for player: " + playerId.id());
                });

        log.debug("[{}] Loaded library for player {} containing {} entries",
                CLASS_NAME, playerId.id(), library.getEntries().size());

        List<PlayerGameView> gameViews = library.getEntries()
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue().isOwned())
                .map(entry -> toView(entry.getKey(), entry.getValue()))
                .toList();

        log.debug("[{}] Returning {} owned games for player {}",
                CLASS_NAME, gameViews.size(), playerId.id());

        return new PlayerGamesView(gameViews);
    }

    private PlayerGameView toView(GameId gameId, LibraryEntry entry) {

        log.debug("[{}] Loading catalog entry for game {}", CLASS_NAME, gameId.id());

        GameCatalogEntry catalogEntry =
                loadGameCatalogPort.findById(gameId)
                        .orElseThrow(() -> {
                            log.debug("[{}] Game {} not found in catalog", CLASS_NAME, gameId.id());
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
