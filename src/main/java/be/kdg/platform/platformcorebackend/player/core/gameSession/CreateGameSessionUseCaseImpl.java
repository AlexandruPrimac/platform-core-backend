package be.kdg.platform.platformcorebackend.player.core.gameSession;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameSession;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionPlayerType;
import be.kdg.platform.platformcorebackend.player.domain.enums.gameSession.GameSessionSide;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.CreateGameSessionResult;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.GameSessionPlayer;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.CreateGameSessionCommand;
import be.kdg.platform.platformcorebackend.player.port.in.gameSession.CreateGameSessionUseCase;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.CreateGameSessionPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameSession.UpdateGameSessionPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateGameSessionUseCaseImpl implements CreateGameSessionUseCase {

    private static final String CLASS_NAME = CreateGameSessionUseCaseImpl.class.getSimpleName();

    private final CreateGameSessionPort createGameSessionPort;
    private final UpdateGameSessionPort updateGameSessionPort;
    private final GameLaunchUrlBuilder gameLaunchUrlBuilder;

    @Override
    public CreateGameSessionResult CreateGameSession(CreateGameSessionCommand command) {
        log.debug("[{}] Creating GameSession for gameId={}", CLASS_NAME, command.gameId());

        UUID matchId = UUID.randomUUID();
        List<GameSessionPlayer> players = new ArrayList<>();

        //Assign Player 1
        players.add(new GameSessionPlayer(
                new PlayerId(command.player1Id()),
                GameSessionPlayerType.HUMAN,
                GameSessionSide.P1
        ));


        //Assign Player 2
        if (command.mode() == GameSessionMode.MULTIPLAYER) {
            // Real human opponent
            players.add(new GameSessionPlayer(
                    new PlayerId(command.player2Id()),
                    GameSessionPlayerType.HUMAN,
                    GameSessionSide.P2
            ));
        }
        //To-do Assign AI

        String callbackUrl = "http://localhost:8080/api/game-sessions/" + matchId + "/finish";

        GameSession session = GameSession.create(
                new GameMatchId(matchId),
                new GameId(command.gameId()),
                players,
                command.mode(),
                callbackUrl
        );

        createGameSessionPort.create(session);

        session.start();

        updateGameSessionPort.update(session);

        String launchUrl = gameLaunchUrlBuilder.buildLaunchUrl(session);

        log.debug("[{}] GameSession {} created → Launch URL: {}", CLASS_NAME, matchId, launchUrl);
        return new CreateGameSessionResult(session, launchUrl);
    }
}
