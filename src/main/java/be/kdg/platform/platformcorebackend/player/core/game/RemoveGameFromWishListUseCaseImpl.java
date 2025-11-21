package be.kdg.platform.platformcorebackend.player.core.game;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.RemoveGameFromWishListCommand;
import be.kdg.platform.platformcorebackend.player.port.in.game.RemoveGameFromWishListUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.UpdatePlayerLibraryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RemoveGameFromWishListUseCaseImpl implements RemoveGameFromWishListUseCase {

    private final UpdatePlayerLibraryPort updatePlayerLibraryPort;
    private final LoadPlayerLibraryPort loadPlayerLibraryPort;

    @Override
    @Transactional
    public void removeGameFromWishList(RemoveGameFromWishListCommand command) {
        PlayerId playerId = command.playerId();
        GameId gameId = command.gameId();

        log.debug("[RemoveGameFromWishListUseCaseImpl] Request to remove game {} from wishlist for player {}",
                gameId.id(), playerId.id());

        PlayerGameLibrary pgl = loadPlayerLibraryPort
                .loadLibrary(playerId)
                .orElseThrow(() -> {
                    log.debug("[RemoveGameFromWishListUseCaseImpl] Player game library not found for player {}",
                            playerId.id());
                    return new DomainException("Player game library not found for player " + playerId.id());
                });

        log.debug("[RemoveGameFromWishListUseCaseImpl] Loaded game library for player {}", playerId.id());

        pgl.removeFromWishlist(gameId);

        updatePlayerLibraryPort.updateLibrary(pgl);

        log.debug("[RemoveGameFromWishListUseCaseImpl] Game {} removed from wishlist for player {}",
                gameId.id(), playerId.id());
    }

}
