package be.kdg.platform.platformcorebackend.player.core.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.JoinLobbyUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LoadLobbyPort;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.UpdateLobbyPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class JoinLobbyUseCaseImpl implements JoinLobbyUseCase {

    private static final String CLASS_NAME = JoinLobbyUseCaseImpl.class.getSimpleName();

    /**
     * Ports
     */
    private final LoadLobbyPort loadLobbyPort;
    private final UpdateLobbyPort updateLobbyPort;

    @Override
    public Lobby joinLobby(LobbyId lobbyId, PlayerId playerId) {
        log.debug("[{}] Player {} attempting to join lobby {}", CLASS_NAME, playerId.id(), lobbyId.id());

        Lobby lobby = loadLobbyPort.loadById(lobbyId.id())
                .orElseThrow(() -> {
                    log.warn("[{}] Lobby not found: {}", CLASS_NAME, lobbyId.id());
                    return new IllegalArgumentException("Lobby not found: " + lobbyId.id());
                });

        lobby.join(playerId.id());

        log.debug("[{}] Player {} successfully joined lobby {}", CLASS_NAME, playerId.id(), lobbyId.id());

        return updateLobbyPort.update(lobby);
    }

    @Override
    public Lobby joinLobbyByInviteCode(String inviteCode, PlayerId playerId) {
        log.debug("[{}] Player {} attempting to join lobby via invite code '{}'", CLASS_NAME, playerId.id(), inviteCode);

        Lobby lobby = loadLobbyPort.loadByInviteCode(inviteCode)
                .orElseThrow(() -> {
                    log.warn("[{}] Lobby not found for invite code '{}'", CLASS_NAME, inviteCode);
                    return new IllegalArgumentException("Lobby not found for invite code: " + inviteCode);
                });

        lobby.join(playerId.id());

        log.debug("[{}] Player {} successfully joined lobby {} via invite code '{}'", CLASS_NAME, playerId.id(), lobby.getId().id(), inviteCode);

        return updateLobbyPort.update(lobby);
    }
}
