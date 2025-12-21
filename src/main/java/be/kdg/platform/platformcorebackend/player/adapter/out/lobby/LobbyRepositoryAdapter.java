package be.kdg.platform.platformcorebackend.player.adapter.out.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.CreateLobbyPort;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.UpdateLobbyPort;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LoadLobbyPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
/**
 * Adapter for lobby repository persistence.
 */

@Component
@RequiredArgsConstructor
public class LobbyRepositoryAdapter implements CreateLobbyPort, UpdateLobbyPort, LoadLobbyPort {

    private final LobbyJpaRepository jpaRepository;

    @Override
    public Lobby create(Lobby lobby) {
        return saveInternal(lobby);
    }

    @Override
    public Lobby update(Lobby lobby) {
        return saveInternal(lobby);
    }

    @Override
    public Optional<Lobby> loadById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Lobby> loadByInviteCode(String inviteCode) {
        return jpaRepository.findByInviteCode(inviteCode)
                .map(this::toDomain);
    }

    private Lobby saveInternal(Lobby lobby) {
        LobbyJpaEntity entity = toEntity(lobby);
        LobbyJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    /**
     * To Entity
     */
    private LobbyJpaEntity toEntity(Lobby lobby) {
        LobbyJpaEntity e = new LobbyJpaEntity();

        e.setId(lobby.getId().id());
        e.setGameId(lobby.getGameId().id());
        e.setOwnerPlayerId(lobby.getOwnerPlayerId().id());
        e.setInviteCode(lobby.getInviteCode());
        e.setOpponentPlayerId(
                lobby.getOpponentPlayerId() != null ? lobby.getOpponentPlayerId().id() : null
        );
        e.setAiDifficulty(lobby.getAidifficulty());
        e.setMode(lobby.getMode());
        e.setStatus(lobby.getStatus());
        e.setCreatedAt(lobby.getCreatedAt());
        e.setUpdatedAt(lobby.getUpdatedAt());
        return e;
    }

    /// To Domain
    private Lobby toDomain(LobbyJpaEntity e) {
        return new Lobby(
                new LobbyId(e.getId()),
                new GameId(e.getGameId()),
                new PlayerId(e.getOwnerPlayerId()),
                e.getInviteCode(),
                e.getOpponentPlayerId() != null ? new PlayerId(e.getOpponentPlayerId()) : null,
                e.getAiDifficulty(),
                e.getMode(),
                e.getStatus(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
