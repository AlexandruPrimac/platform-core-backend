package be.kdg.platform.platformcorebackend.player.adapter.out.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.CreateGameSessionPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.LoadGameSessionPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.UpdateGameSessionPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Adapter for game session jpa persistence.
 */
@Repository
@RequiredArgsConstructor
public class GameSessionJpaAdapter implements LoadGameSessionPort, CreateGameSessionPort, UpdateGameSessionPort {

    private final GameSessionJpaRepository jpaRepository;
    private final GameSessionMapper mapper;

    @Override
    @Transactional
    public Optional<GameSession> loadById(GameMatchId matchId) {
        return jpaRepository.findById(matchId.id())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional
    public void create(GameSession session) {
        jpaRepository.save(mapper.toEntity(session));
    }

    @Override
    @Transactional
    public void update(GameSession session) {
        jpaRepository.save(mapper.toEntity(session));
    }
}
