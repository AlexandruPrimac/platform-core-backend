package be.kdg.platform.platformcorebackend.player.adapater.out.player;

import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PlayerRepositoryAdapter implements PlayerRepositoryPort {

    private final SpringDataPlayerRepository jpa;

    public PlayerRepositoryAdapter(SpringDataPlayerRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Player save(Player player) {
        PlayerJpaEntity entity =
                new PlayerJpaEntity(player.getId().value(), player.getUsername(), player.getEmail());
        PlayerJpaEntity saved = jpa.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Player> findById(PlayerId id) {
        return jpa.findById(id.value()).map(this::toDomain);
    }

    private Player toDomain(PlayerJpaEntity entity) {
        return new Player(new PlayerId(entity.getId()),
                entity.getUsername(),
                entity.getEmail());
    }
}