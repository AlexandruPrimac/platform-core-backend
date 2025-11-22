//package be.kdg.platform.platformcorebackend.player.core.lobby;
//
//import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
//import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;
//import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
//import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
//import be.kdg.platform.platformcorebackend.player.port.in.lobby.ChooseLobbyModeUseCase;
//import be.kdg.platform.platformcorebackend.player.port.in.lobby.CreateLobbyUseCase;
//import be.kdg.platform.platformcorebackend.player.port.in.lobby.GetLobbyUseCase;
//import be.kdg.platform.platformcorebackend.player.port.in.lobby.JoinLobbyUseCase;
//import be.kdg.platform.platformcorebackend.player.port.out.lobby.LobbyRepositoryPort;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.Optional;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//@Transactional
//public class LobbyService implements
//        ChooseLobbyModeUseCase,
//        JoinLobbyUseCase,
//        GetLobbyUseCase {
//
//    private final LobbyRepositoryPort lobbyRepository;
//
//
//    @Override
//    public Lobby chooseMode(UUID lobbyId, UUID playerId, String modeName) {
//        Lobby lobby = lobbyRepository.findById(lobbyId)
//                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));
//
//        if (!lobby.getOwnerPlayerId().equals(playerId)) {
//            throw new IllegalStateException("Only the owner can choose the mode");
//        }
//
//        LobbyMode mode = LobbyMode.valueOf(modeName);
//
//        switch (mode) {
//            case AI -> lobby.chooseAiMode();
//            case MULTIPLAYER -> lobby.chooseMultiplayerMode();
//            default -> throw new IllegalArgumentException("Unsupported mode: " + modeName);
//        }
//
//
//
//        return lobbyRepository.save(lobby);
//    }
//
//
//    @Override
//    public Lobby joinLobby(UUID lobbyId, UUID playerId) {
//        Lobby lobby = lobbyRepository.findById(lobbyId)
//                .orElseThrow(() -> new IllegalArgumentException("Lobby not found: " + lobbyId));
//
//
//        lobby.join(playerId);
//
//
//        return lobbyRepository.save(lobby);
//    }
//
//
//    @Override
//    public Lobby joinLobbyByInviteCode(String inviteCode, UUID playerId) {
//        Lobby lobby = lobbyRepository.findByInviteCode(inviteCode)
//                .orElseThrow(() ->
//                        new IllegalArgumentException("Lobby not found for invite code: " + inviteCode)
//                );
//
//        lobby.join(playerId);
//
//
//        return lobbyRepository.save(lobby);
//    }
//
//
//    @Override
//    @Transactional(readOnly = true)
//    public Optional<Lobby> getLobby(UUID lobbyId) {
//        return lobbyRepository.findById(lobbyId);
//    }
//}