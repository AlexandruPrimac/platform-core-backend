package be.kdg.platform.platformcorebackend.lobby.adapter.in.rest;

import be.kdg.platform.platformcorebackend.lobby.core.LobbyService;
import be.kdg.platform.platformcorebackend.lobby.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.lobby.port.in.ChooseLobbyModeUseCase;
import be.kdg.platform.platformcorebackend.lobby.port.in.CreateLobbyUseCase;
import be.kdg.platform.platformcorebackend.lobby.port.in.GetLobbyUseCase;
import be.kdg.platform.platformcorebackend.lobby.port.in.JoinLobbyUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/lobbies")
@RequiredArgsConstructor
public class LobbyController {

    private final CreateLobbyUseCase createLobbyUseCase;
    private final ChooseLobbyModeUseCase chooseLobbyModeUseCase;
    private final JoinLobbyUseCase joinLobbyUseCase;
    private final GetLobbyUseCase getLobbyUseCase;
    private final LobbyService lobbyService;

    @PostMapping
    public ResponseEntity<LobbyResponse> createLobby(@RequestBody CreateLobbyRequest request) {
        Lobby lobby = createLobbyUseCase.createLobby(request.gameId(), request.playerId());
        return ResponseEntity.ok(toResponse(lobby));
    }

    @PostMapping("/{lobbyId}/mode")
    public ResponseEntity<LobbyResponse> chooseMode(
            @PathVariable UUID lobbyId,
            @RequestBody ChooseModeRequest request
    ) {
        Lobby lobby = chooseLobbyModeUseCase.chooseMode(
                lobbyId,
                request.playerId(),
                request.mode().name()
        );
        return ResponseEntity.ok(toResponse(lobby));
    }

    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<LobbyResponse> joinLobby(
            @PathVariable UUID lobbyId,
            @RequestBody JoinLobbyRequest request
    ) {
        Lobby lobby = joinLobbyUseCase.joinLobby(lobbyId, request.playerId());
        return ResponseEntity.ok(toResponse(lobby));
    }

    @GetMapping("/{lobbyId}")
    public ResponseEntity<LobbyResponse> getLobby(@PathVariable UUID lobbyId) {
        return getLobbyUseCase.getLobby(lobbyId)
                .map(l -> ResponseEntity.ok(toResponse(l)))
                .orElse(ResponseEntity.notFound().build());
    }

    private LobbyResponse toResponse(Lobby lobby) {
        return new LobbyResponse(
                lobby.getId(),
                lobby.getInviteCode(),
                lobby.getGameId(),
                lobby.getOwnerPlayerId(),
                lobby.getOpponentPlayerId(),
                lobby.getMode(),
                lobby.getStatus()
        );
    }

    @PostMapping("/join-by-code")
    public ResponseEntity<LobbyResponse> joinByInviteCode(@RequestBody JoinLobbyByInviteCodeRequest request) {
        Lobby lobby = lobbyService.joinLobbyByInviteCode(request.inviteCode(), request.playerId());
        return ResponseEntity.ok(toResponse(lobby));
    }


}
