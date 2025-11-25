package be.kdg.platform.platformcorebackend.player.core.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import org.springframework.stereotype.Component;

@Component
public class GameSessionTokenGenerator {
    public String generateToken(GameSession session) {
        return "dummy-token";
    }
}
