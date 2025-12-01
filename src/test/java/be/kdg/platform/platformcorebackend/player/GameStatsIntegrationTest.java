package be.kdg.platform.platformcorebackend.player;

import be.kdg.platform.platformcorebackend.player.adapter.out.gameStats.PlayerGameStatsRepository;
import be.kdg.platform.platformcorebackend.player.domain.events.GameSessionFinishedEvent;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameMatchId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for the complete game stats tracking flow.
 *
 * This test verifies that:
 * 1. GameSessionFinishedEvent is published
 * 2. GameStatsEventListener processes the event
 * 3. PlayerGameStats are created/updated in the database
 * 4. Stats can be queried from the repository
 *
 * Run this test to verify the entire stats system works without playing a real game.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Game Stats Integration Test")
class GameStatsIntegrationTest {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private PlayerGameStatsRepository statsRepository;

    @Test
    @DisplayName("Should track stats when game session finishes")
    void shouldTrackStatsWhenGameSessionFinishes() throws InterruptedException {
        // Arrange
        GameMatchId matchId = new GameMatchId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerId player1Id = new PlayerId(UUID.randomUUID());
        PlayerId player2Id = new PlayerId(UUID.randomUUID());

        Instant startTime = Instant.now().minusSeconds(600); // Started 10 minutes ago
        Instant finishTime = Instant.now();

        Map<String, Object> gameStats = new HashMap<>();
        gameStats.put("moves", 42);
        gameStats.put("score", 1500);
        gameStats.put("duration", 600);
        gameStats.put("pieces_captured", 5);

        GameSessionFinishedEvent event = new GameSessionFinishedEvent(
                matchId,
                gameId,
                List.of(player1Id, player2Id),
                player1Id, // player1 wins
                startTime,
                finishTime,
                gameStats
        );

        // Act
        System.out.println("Publishing GameSessionFinishedEvent...");
        eventPublisher.publishEvent(event);

        // Wait for async event processing
        Thread.sleep(500);

        // Assert - Check Player 1 (Winner)
        var player1Stats = statsRepository.findByPlayerIdAndGameId(
                player1Id.id(),
                gameId.id()
        );

        assertThat(player1Stats).isPresent();
        assertThat(player1Stats.get().getGamesPlayed()).isEqualTo(1);
        assertThat(player1Stats.get().getWins()).isEqualTo(1);
        assertThat(player1Stats.get().getLosses()).isEqualTo(0);
        assertThat(player1Stats.get().getDraws()).isEqualTo(0);
        assertThat(player1Stats.get().getTotalPlaytimeSeconds()).isEqualTo(600);

        System.out.println("✓ Player 1 stats verified:");
        System.out.println("  - Games played: " + player1Stats.get().getGamesPlayed());
        System.out.println("  - Wins: " + player1Stats.get().getWins());
        System.out.println("  - Total playtime: " + player1Stats.get().getTotalPlaytimeSeconds() + "s");

        // Assert - Check Player 2 (Loser)
        var player2Stats = statsRepository.findByPlayerIdAndGameId(
                player2Id.id(),
                gameId.id()
        );

        assertThat(player2Stats).isPresent();
        assertThat(player2Stats.get().getGamesPlayed()).isEqualTo(1);
        assertThat(player2Stats.get().getWins()).isEqualTo(0);
        assertThat(player2Stats.get().getLosses()).isEqualTo(1);
        assertThat(player2Stats.get().getDraws()).isEqualTo(0);

        System.out.println("✓ Player 2 stats verified:");
        System.out.println("  - Games played: " + player2Stats.get().getGamesPlayed());
        System.out.println("  - Losses: " + player2Stats.get().getLosses());

        System.out.println("\n✅ Game stats integration test PASSED!");
    }

    @Test
    @DisplayName("Should update existing stats when player plays same game again")
    void shouldUpdateExistingStatsWhenPlayerPlaysSameGameAgain() throws InterruptedException {
        // Arrange - First game
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        // Game 1: Player wins
        publishGameEvent(gameId, playerId, playerId, Map.of("moves", 30));
        Thread.sleep(200);

        // Game 2: Player wins again
        publishGameEvent(gameId, playerId, playerId, Map.of("moves", 40));
        Thread.sleep(200);

        // Game 3: Player loses
        PlayerId opponentId = new PlayerId(UUID.randomUUID());
        publishGameEvent(gameId, playerId, opponentId, Map.of("moves", 35));
        Thread.sleep(200);

        // Assert
        var stats = statsRepository.findByPlayerIdAndGameId(playerId.id(), gameId.id());

        assertThat(stats).isPresent();
        assertThat(stats.get().getGamesPlayed()).isEqualTo(3);
        assertThat(stats.get().getWins()).isEqualTo(2);
        assertThat(stats.get().getLosses()).isEqualTo(1);

        System.out.println("✓ Cumulative stats verified:");
        System.out.println("  - Total games: " + stats.get().getGamesPlayed());
        System.out.println("  - Wins: " + stats.get().getWins());
        System.out.println("  - Losses: " + stats.get().getLosses());

        System.out.println("\n✅ Cumulative stats test PASSED!");
    }

    @Test
    @DisplayName("Should track draw correctly")
    void shouldTrackDrawCorrectly() throws InterruptedException {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerId player1Id = new PlayerId(UUID.randomUUID());
        PlayerId player2Id = new PlayerId(UUID.randomUUID());

        GameSessionFinishedEvent event = new GameSessionFinishedEvent(
                new GameMatchId(UUID.randomUUID()),
                gameId,
                List.of(player1Id, player2Id),
                null, // No winner = draw
                Instant.now().minusSeconds(300),
                Instant.now(),
                new HashMap<>()
        );

        // Act
        eventPublisher.publishEvent(event);
        Thread.sleep(200);

        // Assert
        var player1Stats = statsRepository.findByPlayerIdAndGameId(player1Id.id(), gameId.id());
        var player2Stats = statsRepository.findByPlayerIdAndGameId(player2Id.id(), gameId.id());

        assertThat(player1Stats.get().getDraws()).isEqualTo(1);
        assertThat(player1Stats.get().getWins()).isEqualTo(0);
        assertThat(player1Stats.get().getLosses()).isEqualTo(0);

        assertThat(player2Stats.get().getDraws()).isEqualTo(1);
        assertThat(player2Stats.get().getWins()).isEqualTo(0);
        assertThat(player2Stats.get().getLosses()).isEqualTo(0);

        System.out.println("✓ Draw stats verified for both players");
        System.out.println("\n✅ Draw tracking test PASSED!");
    }

    private void publishGameEvent(GameId gameId, PlayerId playerId, PlayerId winnerId, Map<String, Object> stats) {
        GameSessionFinishedEvent event = new GameSessionFinishedEvent(
                new GameMatchId(UUID.randomUUID()),
                gameId,
                List.of(playerId),
                winnerId,
                Instant.now().minusSeconds(300),
                Instant.now(),
                stats
        );
        eventPublisher.publishEvent(event);
    }
}
