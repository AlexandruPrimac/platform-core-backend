package be.kdg.platform.platformcorebackend.player.adapter.out.lobby;

import be.kdg.platform.platformcorebackend.player.domain.enums.AIDifficulty;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA entity for lobby.
 */
@Entity
@Table(name = "lobbies", schema = "platform_core_player")
@Getter
@Setter
public class LobbyJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID gameId;

    @Column(nullable = false)
    private UUID ownerPlayerId;

    @Column(name = "invite_code", nullable = false, unique = true, length = 6)
    private String inviteCode;

    private UUID opponentPlayerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AIDifficulty aiDifficulty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LobbyMode mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LobbyStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant updatedAt;
}

