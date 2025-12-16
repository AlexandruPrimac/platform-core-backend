package be.kdg.platform.platformcorebackend.player.adapter.in;

import be.kdg.platform.platformcorebackend.player.adapter.in.response.achievements.PlayerAchievementResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.playerAchievments.GetPlayerAchievementsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    @GetMapping
    public List<PlayerAchievementResponse> getAll(@PathVariable UUID playerId, @PathVariable UUID gameId) {
        log.debug("Fetching achievements for player {} and game {}", playerId, gameId);

        return getPlayerAchievementsUseCase
                .getAll(new PlayerId(playerId), new GameId(gameId))
                .stream()
                .map(result -> {
                    var catalog = result.achievement();
                    var playerAchievement = result.playerAchievement();

                    return new PlayerAchievementResponse(
                            catalog.getAchievementKey(),
                            catalog.getName(),
                            catalog.getDescription(),
                            catalog.getIconUrl(),
                            catalog.getPoints(),
                            playerAchievement != null && playerAchievement.isUnlocked(),
                            playerAchievement != null ? playerAchievement.getCurrentProgress() : null,
                            catalog.getTargetValue(),
                            playerAchievement != null ? playerAchievement.getCompletedAt() : null
                    );
                })
                .toList();
    }
}
