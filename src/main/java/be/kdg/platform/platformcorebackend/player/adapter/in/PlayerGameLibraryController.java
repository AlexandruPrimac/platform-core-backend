package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.PlayerGamesMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.PlayerGameViewResponse;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.PlayerGamesViewResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGameView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerGamesView;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.ViewPlayerGamesUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerGameLibraryController {

    /**
     * UseCases
     */
    private final ViewPlayerGamesUseCase viewPlayerGamesUseCase;

    /**
     * Mappers
     */
    private final PlayerGamesMapper playerGamesMapper;

    @GetMapping("/{playerId}/games")
    public ResponseEntity<PlayerGamesViewResponse> getPlayerGames(@PathVariable String playerId) {

        PlayerId id = PlayerId.from(playerId);
        log.debug("[PlayerGameLibraryController] Request to view games for player {}", id.id());

        PlayerGamesView domainView = viewPlayerGamesUseCase.viewPlayerGames(id);
        PlayerGamesViewResponse response = playerGamesMapper.toResponse(domainView);

        log.debug("[PlayerGameLibraryController] Retrieved {} games for player {}", response.games().size(), id.id());
        return ResponseEntity.ok(response);
    }

//    @GetMapping("/{playerId}/games/{gameId}")
//    public ResponseEntity<PlayerGameViewResponse> getPlayerGame(
//            @PathVariable String playerId,
//            @PathVariable String gameId
//    ) {
//        PlayerId player = PlayerId.from(playerId);
//        GameId game = GameId.from(gameId);
//
//        log.debug("[PlayerGameLibraryController] Request to view game {} for player {}",
//                game.id(), player.id());
//
//        PlayerGamesView domainView = viewPlayerGamesUseCase.viewPlayerGames(player);
//
//        Optional<PlayerGameView> maybeGame = domainView.games()
//                .stream()
//                .filter(g -> g.gameId().equals(game))
//                .findFirst();
//
//        if (maybeGame.isEmpty()) {
//            log.debug("[PlayerGameLibraryController] Game {} not found in library for player {}",
//                    game.id(), player.id());
//            return ResponseEntity.notFound().build();
//        }
//
//        PlayerGameViewResponse response = playerGamesMapper.toResponse(maybeGame.get());
//
//        log.debug("[PlayerGameLibraryController] Returning game {} for player {}",
//                game.id(), player.id());
//
//        return ResponseEntity.ok(response);
//    }
}
