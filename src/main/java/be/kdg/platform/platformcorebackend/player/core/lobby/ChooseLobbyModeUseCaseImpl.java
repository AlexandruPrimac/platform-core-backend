package be.kdg.platform.platformcorebackend.player.core.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.ChooseLobbyModeUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LoadLobbyPort;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.UpdateLobbyPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChooseLobbyModeUseCaseImpl implements ChooseLobbyModeUseCase {

    private final LoadLobbyPort loadLobbyPort;
    private final UpdateLobbyPort updateLobbyPort;

    @Override
    public Lobby chooseMode(LobbyId lobbyId, PlayerId playerId, String modeName) {

        Lobby lobby = loadLobbyPort.loadById(lobbyId.id())
                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId.id()));

        if (!lobby.getOwnerPlayerId().equals(playerId)) {
            throw new IllegalStateException("Only the owner can choose the mode");
        }

        LobbyMode mode = LobbyMode.valueOf(modeName);

        switch (mode) {
            case AI -> lobby.chooseAiMode();
            case MULTIPLAYER -> lobby.chooseMultiplayerMode();
            default -> throw new IllegalArgumentException("Unsupported mode: " + modeName);
        }

        return updateLobbyPort.update(lobby);
    }
}
