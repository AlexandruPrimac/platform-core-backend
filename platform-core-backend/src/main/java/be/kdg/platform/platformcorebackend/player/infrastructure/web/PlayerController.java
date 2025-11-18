package be.kdg.platform.platformcorebackend.player.infrastructure.web;

import be.kdg.platform.platformcorebackend.player.domain.model.PlayerId;
import be.kdg.platform.platformcorebackend.player.domain.port.in.GetPlayerUseCase;
import be.kdg.platform.platformcorebackend.player.domain.port.in.RegisterPlayerUseCase;
import be.kdg.platform.platformcorebackend.player.infrastructure.web.dto.CreatePlayerRequest;
import be.kdg.platform.platformcorebackend.player.infrastructure.web.dto.PlayerResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final RegisterPlayerUseCase registerUseCase;
    private final GetPlayerUseCase getPlayerUseCase;

    public PlayerController(RegisterPlayerUseCase registerUseCase,
                            GetPlayerUseCase getPlayerUseCase) {
        this.registerUseCase = registerUseCase;
        this.getPlayerUseCase = getPlayerUseCase;
    }

    @GetMapping("/ping")
    public String ping() {
        return "player api up";
    }

    @PostMapping
    public ResponseEntity<PlayerResponse> register(@RequestBody @Valid CreatePlayerRequest request) {
        var player = registerUseCase.register(request.username(), request.email());
        var response = new PlayerResponse(player.getId().value(), player.getUsername(), player.getEmail());
        return ResponseEntity
                .created(URI.create("/api/players/" + response.id()))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlayerResponse> getById(@PathVariable UUID id) {
        return getPlayerUseCase.getById(new PlayerId(id))
                .map(p -> new PlayerResponse(p.getId().value(), p.getUsername(), p.getEmail()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}