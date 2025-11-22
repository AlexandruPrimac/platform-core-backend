package be.kdg.platform.platformcorebackend.player.adapter.out.lobby;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LobbyRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LobbyRepositoryAdapter implements LobbyRepositoryPort {

    private final LobbyJpaRepository jpaRepository;

    @Override
    public Lobby save(Lobby lobby) {
        LobbyJpaEntity entity = toEntity(lobby);
        LobbyJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Lobby> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    private LobbyJpaEntity toEntity(Lobby lobby) {
        LobbyJpaEntity e = new LobbyJpaEntity();
        e.setId(lobby.getId());
        e.setGameId(lobby.getGameId());
        e.setOwnerPlayerId(lobby.getOwnerPlayerId());
        e.setInviteCode(lobby.getInviteCode());
        e.setOpponentPlayerId(lobby.getOpponentPlayerId());
        e.setMode(lobby.getMode());
        e.setStatus(lobby.getStatus());
        e.setCreatedAt(lobby.getCreatedAt());
        e.setUpdatedAt(lobby.getUpdatedAt());
        return e;
    }

    private Lobby toDomain(LobbyJpaEntity e) {
        return new Lobby(
                e.getId(),
                e.getGameId(),
                e.getOwnerPlayerId(),
                e.getInviteCode(),
                e.getOpponentPlayerId(),
                e.getMode(),
                e.getStatus(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );

    }

    @Override
    public Optional<Lobby> findByInviteCode(String inviteCode) {
        return jpaRepository.findByInviteCode(inviteCode)
                .map(this::toDomain);
    }

}
