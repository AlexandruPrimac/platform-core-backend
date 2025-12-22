package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.controllers;

import be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request.BulkCreateGameAchievementsRequest;
import be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request.CreateGameAchievementRequest;
import be.kdg.platform.platformcorebackend.gameRegistry.core.achievement.CreateGameAchievementUseCaseImpl;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameAchievement;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.BulkCreateGameAchievementsCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.achievement.CreateGameAchievementCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing game achievements.
 * <p>
 * Only users with role {@code developer} or {@code admin} are allowed
 * to create achievements for a game.
 */
@Slf4j
@RestController
@RequestMapping("/api/game-registry")
@RequiredArgsConstructor
public class GameAchievementController {

    private static final String CLASS_NAME = GameAchievementController.class.getSimpleName();

    /// UseCases
    private final CreateGameAchievementUseCaseImpl createGameAchievementUseCase;

    /**
     * Create a single game achievement.
     */
    @PostMapping("/games/{gameId}/achievements")
    @PreAuthorize("hasAnyAuthority('developer', 'admin')")
    public ResponseEntity<GameAchievement> createOne(
            @PathVariable String gameId,
            @Valid @RequestBody CreateGameAchievementRequest request
    ) {
        log.info("[{}] Request to create single GameAchievement for game [{}]",
                CLASS_NAME,
                gameId
        );

        CreateGameAchievementCommand command = new CreateGameAchievementCommand(
                GameId.from(gameId),
                request.achievementKey(),
                request.name(),
                request.description(),
                request.achievementType(),
                request.targetValue(),
                request.iconUrl(),
                request.points()
        );

        GameAchievement created = createGameAchievementUseCase.createOne(command);

        log.info("[{}] Successfully created GameAchievement [{}] for game [{}]",
                CLASS_NAME,
                created.getAchievementKey(),
                gameId
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Create multiple game achievements in bulk.
     */
    @PostMapping("/games/{gameId}/achievements/bulk")
    @PreAuthorize("hasAnyAuthority('developer', 'admin')")
    public ResponseEntity<List<GameAchievement>> createMany(
            @PathVariable String gameId,
            @Valid @RequestBody BulkCreateGameAchievementsRequest request
    ) {
        log.info("[{}] Request to bulk create [{}] GameAchievements for game [{}]",
                CLASS_NAME,
                request.achievements() != null ? request.achievements().size() : 0,
                gameId
        );

        GameId gid = GameId.from(gameId);

        List<CreateGameAchievementCommand> commands = request.achievements().stream()
                .map(a -> new CreateGameAchievementCommand(
                        gid,
                        a.achievementKey(),
                        a.name(),
                        a.description(),
                        a.achievementType(),
                        a.targetValue(),
                        a.iconUrl(),
                        a.points()
                ))
                .toList();

        BulkCreateGameAchievementsCommand bulkCommand =
                new BulkCreateGameAchievementsCommand(gid, commands);

        List<GameAchievement> created =
                createGameAchievementUseCase.createMany(bulkCommand);

        log.info("[{}] Successfully bulk created [{}] GameAchievements for game [{}]",
                CLASS_NAME,
                created.size(),
                gameId
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
