package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.PlayerGamesMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.PlayerGameViewResponse;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.PlayerGamesViewResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGameView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGamesView;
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

@Slf4j
@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerGameLibraryController {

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
        log.debug("[PlayerGameLibraryController] Request to view games for player {}", id.id());

        PlayerGamesView domainView = getPlayerGamesUseCase.getPlayerGames(id);
        PlayerGamesViewResponse response = playerGamesMapper.toResponse(domainView);

        log.debug("[PlayerGameLibraryController] Retrieved {} games for player {}", response.games().size(), id.id());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{playerId}/games/{gameId}")
    public ResponseEntity<PlayerGameViewResponse> getPlayerGame(
            @PathVariable String playerId,
            @PathVariable String gameId
    ) {
        PlayerId pId = PlayerId.from(playerId);
        GameId gId = GameId.from(gameId);

        log.debug("[PlayerGameLibraryController] Request to view game {} for player {}",
                gId.id(), pId.id());

        PlayerGameView domainView = getPlayerGameUseCase.getPlayerGame(pId, gId);
        PlayerGameViewResponse response = playerGamesMapper.toResponse(domainView);

        log.debug("[PlayerGameLibraryController] Retrieved game {} ({}) for player {}",
                gId.id(), response.name(), pId.id());

        return ResponseEntity.ok(response);
    }

}
