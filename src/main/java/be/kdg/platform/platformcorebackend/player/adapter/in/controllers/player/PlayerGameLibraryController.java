package be.kdg.platform.platformcorebackend.player.adapter.in.controllers.player;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.player.PlayerGamesMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.player.PlayerGameViewResponse;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.player.PlayerGamesViewResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGameView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.player.PlayerGamesView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.GetPlayerGameUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.game.GetPlayerGamesUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for retrieving player game library information.
 * <p>
 * Provides endpoints to view all games in a player's library and details
 * about specific games owned by a player.
 */
@Slf4j
@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerGameLibraryController {

    private static final String CLASS_NAME = PlayerGameLibraryController.class.getSimpleName();

    /**
     * UseCases
     */
    private final GetPlayerGamesUseCase getPlayerGamesUseCase;
    private final GetPlayerGameUseCase getPlayerGameUseCase;

    /**
     * Mappers
     */
    private final PlayerGamesMapper playerGamesMapper;

    @GetMapping("/{playerId}/games")
    public ResponseEntity<PlayerGamesViewResponse> getPlayerGames(@PathVariable String playerId) {

        PlayerId id = PlayerId.from(playerId);
        log.debug("[{}] Request to view games for player {}", CLASS_NAME, id.id());

        PlayerGamesView domainView = getPlayerGamesUseCase.getPlayerGames(id);
        PlayerGamesViewResponse response = playerGamesMapper.toResponse(domainView);

        log.debug("[{}] Retrieved {} games for player {}", CLASS_NAME, response.games().size(), id.id());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{playerId}/games/{gameId}")
    public ResponseEntity<PlayerGameViewResponse> getPlayerGame(
            @PathVariable String playerId,
            @PathVariable String gameId
    ) {
        PlayerId pId = PlayerId.from(playerId);
        GameId gId = GameId.from(gameId);

        log.debug("[{}] Request to view game {} for player {}",
                CLASS_NAME, gId.id(), pId.id());

        PlayerGameView domainView = getPlayerGameUseCase.getPlayerGame(pId, gId);
        PlayerGameViewResponse response = playerGamesMapper.toResponse(domainView);

        log.debug("[{}] Retrieved game {} ({}) for player {}",
                CLASS_NAME, gId.id(), response.name(), pId.id());

        return ResponseEntity.ok(response);
    }

}
