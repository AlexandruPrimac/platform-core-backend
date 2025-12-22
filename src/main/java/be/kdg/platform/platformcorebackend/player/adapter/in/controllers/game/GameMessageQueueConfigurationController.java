package be.kdg.platform.platformcorebackend.player.adapter.in.controllers.game;

import be.kdg.platform.platformcorebackend.player.adapter.in.mapper.game.GameMessageQueueConfigurationMapper;
import be.kdg.platform.platformcorebackend.player.adapter.in.request.message.ConfigureGameMessageChannelsRequest;
import be.kdg.platform.platformcorebackend.player.adapter.in.response.messageQueueConfig.GameMessageQueueConfigurationResponse;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.GameCatalogEntry;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.configureChannels.ConfigureGameMessageChannelsCommand;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.configureChannels.ConfigureGameMessageChannelsUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.GetGameMessageChannelsUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.messageQueue.ResetGameMessageChannelsUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for managing game message queue infrastructure.
 * Note: This now reads from game_catalog projection (channels are managed in another BC).
 * The PUT endpoint triggers infrastructure setup based on existing catalog data.
 */
@RestController
@RequestMapping("/api/games/{gameId}/message-channels")
@RequiredArgsConstructor
@Slf4j
public class GameMessageQueueConfigurationController {

    private static final String CLASS_NAME = GameMessageQueueConfigurationController.class.getSimpleName();

    /// UseCases
    private final ConfigureGameMessageChannelsUseCase configureUseCase;
    private final GetGameMessageChannelsUseCase getUseCase;
    private final ResetGameMessageChannelsUseCase resetUseCase;
    private final GameMessageQueueConfigurationMapper mapper;

    /**
     * Setup RabbitMQ infrastructure based on existing game catalog projection.
     * This endpoint does NOT modify channel configuration (that's managed by another BC).
     */
    @PutMapping
    public GameMessageQueueConfigurationResponse configure(
            @PathVariable UUID gameId,
            @RequestBody @Valid ConfigureGameMessageChannelsRequest request
    ) {
        log.debug("[{}] PUT /api/games/{}/message-channels", CLASS_NAME, gameId);

        ConfigureGameMessageChannelsCommand command = mapper.toCommand(gameId, request);
        GameCatalogEntry catalog = configureUseCase.configureChannels(command);

        return mapper.toResponse(catalog);
    }

    @GetMapping
    public ResponseEntity<GameMessageQueueConfigurationResponse> get(
            @PathVariable UUID gameId
    ) {
        log.debug("[{}] GET /api/games/{}/message-channels", CLASS_NAME, gameId);

        GameCatalogEntry catalog = getUseCase.getByGameId(gameId);

        return ResponseEntity.ok(mapper.toResponse(catalog));
    }

    @DeleteMapping
    public ResponseEntity<Void> reset(@PathVariable UUID gameId) {
        log.debug("[{}] DELETE /api/games/{}/message-channels", CLASS_NAME, gameId);
        resetUseCase.resetConfiguration(gameId);
        return ResponseEntity.noContent().build();
    }
}