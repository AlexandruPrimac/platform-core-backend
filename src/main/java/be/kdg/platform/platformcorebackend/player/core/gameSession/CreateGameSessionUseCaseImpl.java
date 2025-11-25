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
    private final PlayerGameUrlBuilder playerGameUrlBuilder;

    @Override
    public CreateGameSessionResult CreateGameSession(CreateGameSessionCommand command) {
        log.debug("[{}] Creating GameSession for gameId={}", CLASS_NAME, command.gameId());

        UUID matchId = UUID.randomUUID();
        GameMatchId gameMatchId = new GameMatchId(matchId);
        GameId gameId = new GameId(command.gameId());


        /*
            BC -> Python Set Up a game

                - PlayerName
                - PlayerName2
                - PlayerId
                - PlayerId2
                - UUID

         */

        List<GameSessionPlayer> players = new ArrayList<>();

        // --- Player 1 ---
        PlayerId player1Id = new PlayerId(command.player1Id());
        String player1Url = playerGameUrlBuilder.buildLaunchUrl(
                gameId,
                gameMatchId,
                GameSessionSide.P1,
                player1Id
        );

        players.add(new GameSessionPlayer(
                player1Id,
                GameSessionPlayerType.HUMAN,
                GameSessionSide.P1,
                player1Url
        ));

        // --- Player 2 (multiplayer only) ---
        if (command.mode() == GameSessionMode.MULTIPLAYER) {
            PlayerId player2Id = new PlayerId(command.player2Id());
            String player2Url = playerGameUrlBuilder.buildLaunchUrl(
                    gameId,
                    gameMatchId,
                    GameSessionSide.P2,
                    player2Id
            );

            players.add(new GameSessionPlayer(
                    player2Id,
                    GameSessionPlayerType.HUMAN,
                    GameSessionSide.P2,
                    player2Url
            ));
        }
        // TODO: Assign AI for singleplayer vs AI if needed

        String callbackUrl = "http://localhost:8080/api/game-sessions/" + matchId + "/finish";

        GameSession session = GameSession.create(
                gameMatchId,
                gameId,
                players,
                command.mode(),
                callbackUrl
        );

        createGameSessionPort.create(session);

        session.start();

        updateGameSessionPort.update(session);

        //String launchUrl = gameLaunchUrlBuilder.buildLaunchUrl(session);
        String launchUrl = "http://localhost:4000/games";

        log.debug("[{}] GameSession {} created → Launch URL: {}", CLASS_NAME, matchId, launchUrl);
        return new CreateGameSessionResult(session, launchUrl);
    }
}
