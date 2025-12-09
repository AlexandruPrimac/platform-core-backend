package be.kdg.platform.platformcorebackend.player.adapter.in.events;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameStats;
import be.kdg.platform.platformcorebackend.player.domain.events.GameSessionFinishedEvent;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.gameStats.LoadPlayerGameStatsPort;
import be.kdg.platform.platformcorebackend.player.port.out.gameStats.UpdatePlayerGameStatsPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link GameStatsEventListener}.
 *
 * <p>Tests verify that game stats are correctly updated when GameSessionFinishedEvent is published.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameStatsEventListener - Unit Tests")
class GameStatsEventListenerTest {

    @Mock
    private LoadPlayerGameStatsPort loadPort;

    @Mock
    private UpdatePlayerGameStatsPort updatePort;

    @InjectMocks
    private GameStatsEventListener listener;

    private GameMatchId matchId;
    private GameId gameId;
    private PlayerId player1Id;
    private PlayerId player2Id;
    private Instant startedAt;
    private Instant finishedAt;

    @BeforeEach
    void setUp() {
        matchId = new GameMatchId(UUID.randomUUID());
        gameId = new GameId(UUID.randomUUID());
        player1Id = new PlayerId(UUID.randomUUID());
        player2Id = new PlayerId(UUID.randomUUID());
        startedAt = Instant.now().minusSeconds(300); // 5 minutes ago
        finishedAt = Instant.now();
    }

    @Test
    @DisplayName("Should create new stats when player has no existing stats for game")
    void shouldCreateNewStats_WhenPlayerHasNoExistingStats() {
        // Arrange
        Map<String, Object> gameStats = Map.of("moves", 25, "score", 1500);
        GameSessionFinishedEvent event = new GameSessionFinishedEvent(
                matchId, gameId,
                List.of(player1Id, player2Id),
                player1Id, // player1 won
                startedAt, finishedAt,
                gameStats
        );

        when(loadPort.loadByPlayerIdAndGameId(any(), any()))
                .thenReturn(Optional.empty()); // No existing stats

        // Act
        listener.onGameSessionFinished(event);

        // Assert
        verify(loadPort, times(2)).loadByPlayerIdAndGameId(any(), eq(gameId));
        verify(updatePort, times(2)).update(any(PlayerGameStats.class));
    }

    @Test
    @DisplayName("Should update existing stats when player has played before")
    void shouldUpdateExistingStats_WhenPlayerHasPlayedBefore() {
        // Arrange
        PlayerGameStats existingStats = PlayerGameStats.create(player1Id, gameId);
        Map<String, Object> gameStats = Map.of("moves", 30);

        GameSessionFinishedEvent event = new GameSessionFinishedEvent(
                matchId, gameId,
                List.of(player1Id),
                player1Id,
                startedAt, finishedAt,
                gameStats
        );

        when(loadPort.loadByPlayerIdAndGameId(player1Id, gameId))
                .thenReturn(Optional.of(existingStats));

        // Act
        listener.onGameSessionFinished(event);

        // Assert
        ArgumentCaptor<PlayerGameStats> statsCaptor = ArgumentCaptor.forClass(PlayerGameStats.class);
        verify(updatePort).update(statsCaptor.capture());

        PlayerGameStats updatedStats = statsCaptor.getValue();
        assertThat(updatedStats.getGamesPlayed()).isEqualTo(1);
        assertThat(updatedStats.getWins()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should record win for winning player")
    void shouldRecordWin_ForWinningPlayer() {
        // Arrange
        Map<String, Object> gameStats = new HashMap<>();
        GameSessionFinishedEvent event = new GameSessionFinishedEvent(
                matchId, gameId,
                List.of(player1Id, player2Id),
                player1Id, // player1 won
                startedAt, finishedAt,
                gameStats
        );

        when(loadPort.loadByPlayerIdAndGameId(any(), any()))
                .thenReturn(Optional.empty());

        // Act
        listener.onGameSessionFinished(event);

        // Assert
        ArgumentCaptor<PlayerGameStats> statsCaptor = ArgumentCaptor.forClass(PlayerGameStats.class);
        verify(updatePort, times(2)).update(statsCaptor.capture());

        List<PlayerGameStats> allUpdates = statsCaptor.getAllValues();

        // Find player1's stats
        PlayerGameStats player1Stats = allUpdates.stream()
                .filter(s -> s.getPlayerId().equals(player1Id))
                .findFirst()
                .orElseThrow();

        // Find player2's stats
        PlayerGameStats player2Stats = allUpdates.stream()
                .filter(s -> s.getPlayerId().equals(player2Id))
                .findFirst()
                .orElseThrow();

        assertThat(player1Stats.getWins()).isEqualTo(1);
        assertThat(player1Stats.getLosses()).isEqualTo(0);
        assertThat(player1Stats.getDraws()).isEqualTo(0);

        assertThat(player2Stats.getWins()).isEqualTo(0);
        assertThat(player2Stats.getLosses()).isEqualTo(1);
        assertThat(player2Stats.getDraws()).isEqualTo(0);
    }

    @Test
    @DisplayName("Should record draw when no winner")
    void shouldRecordDraw_WhenNoWinner() {
        // Arrange
        GameSessionFinishedEvent event = new GameSessionFinishedEvent(
                matchId, gameId,
                List.of(player1Id, player2Id),
                null, // Draw - no winner
                startedAt, finishedAt,
                new HashMap<>()
        );

        when(loadPort.loadByPlayerIdAndGameId(any(), any()))
                .thenReturn(Optional.empty());

        // Act
        listener.onGameSessionFinished(event);

        // Assert
        ArgumentCaptor<PlayerGameStats> statsCaptor = ArgumentCaptor.forClass(PlayerGameStats.class);
        verify(updatePort, times(2)).update(statsCaptor.capture());

        List<PlayerGameStats> allUpdates = statsCaptor.getAllValues();

        for (PlayerGameStats stats : allUpdates) {
            assertThat(stats.getDraws()).isEqualTo(1);
            assertThat(stats.getWins()).isEqualTo(0);
            assertThat(stats.getLosses()).isEqualTo(0);
        }
    }

    @Test
    @DisplayName("Should calculate playtime correctly")
    void shouldCalculatePlaytime_Correctly() {
        // Arrange
        Instant start = Instant.parse("2025-12-01T10:00:00Z");
        Instant finish = Instant.parse("2025-12-01T10:10:00Z"); // 10 minutes = 600 seconds

        GameSessionFinishedEvent event = new GameSessionFinishedEvent(
                matchId, gameId,
                List.of(player1Id),
                player1Id,
                start, finish,
                new HashMap<>()
        );

        when(loadPort.loadByPlayerIdAndGameId(any(), any()))
                .thenReturn(Optional.empty());

        // Act
        listener.onGameSessionFinished(event);

        // Assert
        ArgumentCaptor<PlayerGameStats> statsCaptor = ArgumentCaptor.forClass(PlayerGameStats.class);
        verify(updatePort).update(statsCaptor.capture());

        PlayerGameStats stats = statsCaptor.getValue();
        assertThat(stats.getTotalPlaytimeSeconds()).isEqualTo(600);
        assertThat(stats.getTotalPlaytimeHours()).isCloseTo(0.1666666666666667, org.assertj.core.data.Offset.offset(0.001));
    }

    @Test
    @DisplayName("Should aggregate game-specific stats")
    void shouldAggregateGameSpecificStats() {
        // Arrange
        Map<String, Object> gameStats = new HashMap<>();
        gameStats.put("moves", 25);
        gameStats.put("score", 1500);

        GameSessionFinishedEvent event = new GameSessionFinishedEvent(
                matchId, gameId,
                List.of(player1Id),
                player1Id,
                startedAt, finishedAt,
                gameStats
        );

        when(loadPort.loadByPlayerIdAndGameId(any(), any()))
                .thenReturn(Optional.empty());

        // Act
        listener.onGameSessionFinished(event);

        // Assert
        ArgumentCaptor<PlayerGameStats> statsCaptor = ArgumentCaptor.forClass(PlayerGameStats.class);
        verify(updatePort).update(statsCaptor.capture());

        PlayerGameStats stats = statsCaptor.getValue();
        assertThat(stats.getAggregatedStats()).containsEntry("avgMoves", 25.0);
        assertThat(stats.getAggregatedStats()).containsEntry("totalMoves", 25.0);
        assertThat(stats.getAggregatedStats()).containsEntry("avgScore", 1500.0);
        assertThat(stats.getAggregatedStats()).containsEntry("totalScore", 1500.0);
    }

    @Test
    @DisplayName("Should process all players in game session")
    void shouldProcessAllPlayers_InGameSession() {
        // Arrange
        PlayerId player3Id = new PlayerId(UUID.randomUUID());

        GameSessionFinishedEvent event = new GameSessionFinishedEvent(
                matchId, gameId,
                List.of(player1Id, player2Id, player3Id),
                player1Id,
                startedAt, finishedAt,
                new HashMap<>()
        );

        when(loadPort.loadByPlayerIdAndGameId(any(), any()))
                .thenReturn(Optional.empty());

        // Act
        listener.onGameSessionFinished(event);

        // Assert
        verify(loadPort).loadByPlayerIdAndGameId(player1Id, gameId);
        verify(loadPort).loadByPlayerIdAndGameId(player2Id, gameId);
        verify(loadPort).loadByPlayerIdAndGameId(player3Id, gameId);
        verify(updatePort, times(3)).update(any(PlayerGameStats.class));
    }
}
