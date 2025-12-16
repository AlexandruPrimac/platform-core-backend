package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.PlayerAchievementResponseMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.achievements.PlayerAchievementResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.playerAchievments.GetPlayerAchievementsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/players/{playerId}/games/{gameId}/achievements")
@RequiredArgsConstructor
public class PlayerAchievementsController {

    /// Use Cases
    private final GetPlayerAchievementsUseCase getPlayerAchievementsUseCase;
    private final PlayerAchievementResponseMapper mapper;

    @GetMapping
    public List<PlayerAchievementResponse> getAll(@AuthenticationPrincipal Jwt jwt,  @PathVariable UUID playerId, @PathVariable UUID gameId) {
        log.debug("[PlayerController] GET /api/players/{}", jwt.getSubject());

        return getPlayerAchievementsUseCase
                .getAll(new PlayerId(playerId), new GameId(gameId))
                .stream()
                .map(mapper::toResponse)
                .toList();
    }
}
