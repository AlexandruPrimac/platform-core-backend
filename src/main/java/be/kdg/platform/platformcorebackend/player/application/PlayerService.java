package be.kdg.platform.platformcorebackend.player.application;

import be.kdg.platform.platformcorebackend.player.domain.model.Player;
import be.kdg.platform.platformcorebackend.player.domain.model.PlayerId;
import be.kdg.platform.platformcorebackend.player.domain.port.in.GetPlayerUseCase;
import be.kdg.platform.platformcorebackend.player.domain.port.in.RegisterPlayerUseCase;
import be.kdg.platform.platformcorebackend.player.domain.port.out.PlayerRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class PlayerService implements RegisterPlayerUseCase, GetPlayerUseCase {

    private final PlayerRepositoryPort repository;

    public PlayerService(PlayerRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Player register(String username, String email) {
        Player player = new Player(PlayerId.newId(), username, email);
        return repository.save(player);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Player> getById(PlayerId id) {
        return repository.findById(id);
    }
}