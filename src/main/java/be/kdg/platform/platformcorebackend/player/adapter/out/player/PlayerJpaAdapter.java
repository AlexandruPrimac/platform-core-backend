package be.kdg.platform.platformcorebackend.player.adapter.out.player;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.Player;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.PlayerInfo;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.player.CreatePlayerPort;
import be.kdg.platform.platformcorebackend.player.port.out.player.LoadPlayerPort;
import be.kdg.platform.platformcorebackend.player.port.out.player.UpdatePlayerPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Adapter that connects the Player domain model to the database using JPA.
 *
 * Implements:
 *  - CreatePlayerPort
 *  - LoadPlayerPort
 *  - UpdatePlayerPort
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PlayerJpaAdapter implements CreatePlayerPort, LoadPlayerPort, UpdatePlayerPort {

    private static final String CLASS_NAME = PlayerJpaAdapter.class.getSimpleName();

    private final PlayerJpaRepository playerJpaRepository;

    @Override
    @Transactional
    public Player create(Player player) {
        PlayerJpaEntity entity = toEntity(player);

        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(null);

        playerJpaRepository.save(entity);
        log.info("[{}] Stored player {{}} in the database.", CLASS_NAME, player.getId());

        return player;
    }

    @Override
    public List<Player> loadAllPlayers() {
        return playerJpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Player> findByDisplayNameAndDiscriminator(String displayName, String discriminator) {
        return playerJpaRepository.findByNameAndDiscriminator(displayName, discriminator)
                .map(this::toDomain);
    }

    @Override
    public List<Player> searchPlayers(String partialName) {
        return playerJpaRepository.findByNameContainingIgnoreCase(partialName).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Player> findById(PlayerId playerId) {
        return playerJpaRepository.findById(playerId.id())
                .map(this::toDomain);
    }

    @Override
    @Transactional
    public void update(Player player) {
        PlayerJpaEntity entity = toEntity(player);

        // Preserve createdAt
        playerJpaRepository.findById(player.getId().id())
                .ifPresent(existing -> entity.setCreatedAt(existing.getCreatedAt()));

        entity.setUpdatedAt(LocalDateTime.now());

        playerJpaRepository.save(entity);
        log.info("[{}] Updated player {{}} in the database.", CLASS_NAME, player.getId());
    }

    // ============================
    // Mapping helpers
    // ============================

    private PlayerJpaEntity toEntity(Player player) {
        PlayerJpaEntity entity = new PlayerJpaEntity();

        entity.setId(player.getId().id());

        PlayerInfo info = player.getPlayerInfo();
        entity.setName(info.name());
        entity.setDiscriminator(info.discriminator());
        entity.setEmail(info.email());
        entity.setAvatarUrl(info.avatarUrl());
        entity.setBio(info.bio());

        return entity;
    }

    private Player toDomain(PlayerJpaEntity entity) {
        PlayerInfo info = new PlayerInfo(
                entity.getName(),
                entity.getDiscriminator(),
                entity.getEmail(),
                entity.getAvatarUrl(),
                entity.getBio()
        );

        return new Player(
                new PlayerId(entity.getId()),
                info
        );
    }
}
