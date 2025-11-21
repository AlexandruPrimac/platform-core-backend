package be.kdg.platform.platformcorebackend.player.core.game;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.AddGameToWishListCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.AddGameToWishListUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.catalog.LoadGameCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.UpdatePlayerLibraryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddGameToWishListUseCaseImpl implements AddGameToWishListUseCase {

    private final UpdatePlayerLibraryPort updatePlayerLibraryPort;
    private final LoadPlayerLibraryPort loadPlayerLibraryPort;
    private final LoadGameCatalogPort loadGameCatalogPort;

    @Override
    @Transactional
    public void addGameToWishList(AddGameToWishListCommand command) {
        PlayerId playerId = command.playerId();
        GameId gameId = command.gameId();

        log.debug("[AddGameToWishListUseCaseImpl] Request to add game {} to wishlist for player {}",
                gameId.id(), playerId.id());

        if (!loadGameCatalogPort.exists(gameId)) {
            log.debug("[AddGameToWishListUseCaseImpl] Game {} not found in catalog, aborting wishlist operation for player {}",
                    gameId.id(), playerId.id());
            throw new DomainException("Game not found in catalog: " + gameId.id());
        }

        PlayerGameLibrary pgl = loadPlayerLibraryPort
                .loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[AddGameToWishListUseCaseImpl] Player game library not found for player {}",
                            playerId.id());
                    return new DomainException("Player game library not found for player " + playerId.id());
                });

        log.debug("[AddGameToWishListUseCaseImpl] Loaded game library for player {}", playerId.id());

        pgl.addToWishlist(gameId);

        updatePlayerLibraryPort.updateLibrary(pgl);

        log.debug("[AddGameToWishListUseCaseImpl] Game {} added to wishlist for player {}",
                gameId.id(), playerId.id());
    }
}
