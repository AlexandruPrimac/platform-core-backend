package be.kdg.platform.platformcorebackend.player.core.playerAchievments;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.playerAchievments.GetPlayerAchievementsCommand;
import be.kdg.platform.platformcorebackend.player.port.in.playerAchievments.GetPlayerAchievementsUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.catalog.LoadAchievementCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.LoadPlayerAchievementPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Use case implementation for retrieving all achievements for a player in a specific game.
 * <p>
 * Combines achievement catalog definitions with player progress to show
 * both unlocked and locked achievements.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetAllAchievementsUseCaseImpl implements GetPlayerAchievementsUseCase {

    /**
     * Ports
     */
    private final LoadPlayerAchievementPort loadPlayerAchievementPort;
    private final LoadAchievementCatalogPort loadAchievementCatalogPort;

    @Override
    public List<GetPlayerAchievementsCommand> getAll(
            PlayerId playerId,
            GameId gameId
    ) {

        List<AchievementCatalog> catalog =
                loadAchievementCatalogPort.loadAchievementsForGame(gameId);

        Map<String, PlayerAchievement> playerAchievements =
                loadPlayerAchievementPort
                        .loadPlayerAchievementsForGame(playerId, gameId)
                        .stream()
                        .collect(Collectors.toMap(
                                PlayerAchievement::getAchievementKey,
                                Function.identity()
                        ));

        return catalog.stream()
                .map(achievement -> new GetPlayerAchievementsCommand(
                        achievement,
                        playerAchievements.get(achievement.getAchievementKey())
                ))
                .toList();
    }
}
