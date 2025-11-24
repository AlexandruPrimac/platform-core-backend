package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in;

import be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.mapper.GameMessageQueueConfigurationMapper;
import be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request.ConfigureGameMessageChannelsRequest;
import be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.response.GameMessageQueueConfigurationResponse;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.GameMessageQueueConfiguration;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.ConfigureGameMessageChannelsCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.ConfigureGameMessageChannelsUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.GetGameMessageChannelsUseCase;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.ResetGameMessageChannelsUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/games/{gameId}/message-channels")
@RequiredArgsConstructor
@Slf4j
public class GameMessageQueueConfigurationController {

    private final ConfigureGameMessageChannelsUseCase configureUseCase;
    private final GetGameMessageChannelsUseCase getUseCase;
    private final ResetGameMessageChannelsUseCase resetUseCase;
    private final GameMessageQueueConfigurationMapper mapper;

    @PutMapping
    public GameMessageQueueConfigurationResponse configure(
            @PathVariable UUID gameId,
            @RequestBody @Valid ConfigureGameMessageChannelsRequest request
    ) {
        log.debug("[GameMessageQueueConfigurationController] PUT /api/games/{}/message-channels", gameId);

        ConfigureGameMessageChannelsCommand command = mapper.toCommand(gameId, request);
        GameMessageQueueConfiguration configuration = configureUseCase.configureChannels(command);

        return mapper.toResponse(configuration);
    }

    @GetMapping
    public ResponseEntity<GameMessageQueueConfigurationResponse> get(
            @PathVariable UUID gameId
    ) {
        log.debug("[GameMessageQueueConfigurationController] GET /api/games/{}/message-channels", gameId);

        GameMessageQueueConfiguration configuration = getUseCase.getByGameId(gameId);

        return ResponseEntity.ok(mapper.toResponse(configuration));
    }

    @DeleteMapping
    public ResponseEntity<Void> reset(@PathVariable UUID gameId) {
        log.debug("[GameMessageQueueConfigurationController] DELETE /api/games/{}/message-channels", gameId);
        resetUseCase.resetConfiguration(gameId);
        return ResponseEntity.noContent().build();
    }
}