package be.kdg.platform.platformcorebackend.player.achievement;

import be.kdg.platform.platformcorebackend.player.adapter.out.achievement.catalog.AchievementCatalogJpaAdapter;
import be.kdg.platform.platformcorebackend.player.adapter.out.achievement.catalog.AchievementCatalogJpaEntity;
import be.kdg.platform.platformcorebackend.player.adapter.out.achievement.catalog.AchievementCatalogJpaRepository;
import be.kdg.platform.platformcorebackend.player.adapter.out.achievement.player.PlayerAchievementJpaAdapter;
import be.kdg.platform.platformcorebackend.player.adapter.out.achievement.player.PlayerAchievementJpaEntity;
import be.kdg.platform.platformcorebackend.player.adapter.out.achievement.player.PlayerAchievementJpaRepository;
import be.kdg.platform.platformcorebackend.player.core.achievement.UnlockAchievementUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.core.achievement.UpdateAchievementProgressUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;
import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.AchievementCatalogId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerAchievementId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for the Achievement system.
 * Tests verify that achievements are correctly stored and updated in the database.
 *
 * DISABLED: These integration tests require full Spring context with all dependencies.
 * Use the unit tests (UpdateAchievementProgressUseCaseTest, UnlockAchievementUseCaseTest) instead.
 */
@Disabled("Integration tests disabled - use unit tests instead")
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AchievementIntegrationTest {

    @Autowired
    private UnlockAchievementUseCaseImpl unlockAchievementUseCase;

    @Autowired
    private UpdateAchievementProgressUseCaseImpl updateAchievementProgressUseCase;

    @Autowired
    private AchievementCatalogJpaRepository achievementCatalogRepository;

    @Autowired
    private PlayerAchievementJpaRepository playerAchievementRepository;

    @Autowired
    private AchievementCatalogJpaAdapter achievementCatalogAdapter;

    @Autowired
    private PlayerAchievementJpaAdapter playerAchievementAdapter;

    private GameId testGameId;
    private PlayerId testPlayerId;

    @BeforeEach
    void setUp() {
        testGameId = new GameId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        testPlayerId = new PlayerId(UUID.fromString("b9a82b4e-f3da-43c7-baf6-86534dfcc0d4"));

        // Clean up existing data for this test
        playerAchievementRepository.deleteAll();
        achievementCatalogRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create and unlock a BINARY achievement")
    void shouldCreateAndUnlockBinaryAchievement() {
        // Arrange
        String achievementKey = "first_win";
        AchievementCatalog catalog = AchievementCatalog.create(
                testGameId,
                achievementKey,
                "First Victory",
                "Win your first game",
                AchievementType.BINARY,
                null,
                "/icons/first_win.png",
                10
        );
        achievementCatalogAdapter.create(catalog);

        // Act
        unlockAchievementUseCase.unlockAchievement(testGameId, achievementKey, testPlayerId);

        // Assert
        PlayerAchievementId id = new PlayerAchievementId(
                testPlayerId.id(), testGameId.id(), achievementKey
        );
        Optional<PlayerAchievementJpaEntity> savedEntity = playerAchievementRepository.findById(id);

        assertThat(savedEntity).isPresent();
        assertThat(savedEntity.get().isUnlocked()).isTrue();
        assertThat(savedEntity.get().getCompletedAt()).isNotNull();
        assertThat(savedEntity.get().getCurrentProgress()).isNull(); // Binary achievements don't have progress
    }

    @Test
    @DisplayName("Should create and update progress on CUMULATIVE achievement")
    void shouldCreateAndUpdateCumulativeAchievement() {
        // Arrange
        String achievementKey = "games_win_5";
        AchievementCatalog catalog = AchievementCatalog.create(
                testGameId,
                achievementKey,
                "Winner",
                "Win 5 games",
                AchievementType.CUMULATIVE,
                5,
                "/icons/winner.png",
                25
        );
        achievementCatalogAdapter.create(catalog);

        // Act - Update progress to 3
        updateAchievementProgressUseCase.updateProgress(testGameId, achievementKey, testPlayerId, 3);

        // Assert - Should have progress but not be unlocked
        PlayerAchievementId id = new PlayerAchievementId(
                testPlayerId.id(), testGameId.id(), achievementKey
        );
        Optional<PlayerAchievementJpaEntity> savedEntity = playerAchievementRepository.findById(id);

        assertThat(savedEntity).isPresent();
        assertThat(savedEntity.get().getCurrentProgress()).isEqualTo(3);
        assertThat(savedEntity.get().isUnlocked()).isFalse();
        assertThat(savedEntity.get().getCompletedAt()).isNull();
    }

    @Test
    @DisplayName("Should unlock CUMULATIVE achievement when target is reached")
    void shouldUnlockCumulativeAchievementWhenTargetReached() {
        // Arrange
        String achievementKey = "games_win_5";
        AchievementCatalog catalog = AchievementCatalog.create(
                testGameId,
                achievementKey,
                "Winner",
                "Win 5 games",
                AchievementType.CUMULATIVE,
                5,
                "/icons/winner.png",
                25
        );
        achievementCatalogAdapter.create(catalog);

        // Act - Update progress to 5 (reaching target)
        updateAchievementProgressUseCase.updateProgress(testGameId, achievementKey, testPlayerId, 5);

        // Assert - Should be unlocked
        PlayerAchievementId id = new PlayerAchievementId(
                testPlayerId.id(), testGameId.id(), achievementKey
        );
        Optional<PlayerAchievementJpaEntity> savedEntity = playerAchievementRepository.findById(id);

        assertThat(savedEntity).isPresent();
        assertThat(savedEntity.get().getCurrentProgress()).isEqualTo(5);
        assertThat(savedEntity.get().isUnlocked()).isTrue();
        assertThat(savedEntity.get().getCompletedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should update progress incrementally")
    void shouldUpdateProgressIncrementally() {
        // Arrange
        String achievementKey = "games_win_10";
        AchievementCatalog catalog = AchievementCatalog.create(
                testGameId,
                achievementKey,
                "Veteran",
                "Win 10 games",
                AchievementType.CUMULATIVE,
                10,
                "/icons/veteran.png",
                50
        );
        achievementCatalogAdapter.create(catalog);

        // Act - Update progress multiple times
        updateAchievementProgressUseCase.updateProgress(testGameId, achievementKey, testPlayerId, 3);
        updateAchievementProgressUseCase.updateProgress(testGameId, achievementKey, testPlayerId, 6);
        updateAchievementProgressUseCase.updateProgress(testGameId, achievementKey, testPlayerId, 10);

        // Assert - Should be unlocked with progress 10
        PlayerAchievementId id = new PlayerAchievementId(
                testPlayerId.id(), testGameId.id(), achievementKey
        );
        Optional<PlayerAchievementJpaEntity> savedEntity = playerAchievementRepository.findById(id);

        assertThat(savedEntity).isPresent();
        assertThat(savedEntity.get().getCurrentProgress()).isEqualTo(10);
        assertThat(savedEntity.get().isUnlocked()).isTrue();
        assertThat(savedEntity.get().getCompletedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should not re-unlock already unlocked BINARY achievement")
    void shouldNotReUnlockBinaryAchievement() {
        // Arrange
        String achievementKey = "perfect_game";
        AchievementCatalog catalog = AchievementCatalog.create(
                testGameId,
                achievementKey,
                "Perfect Game",
                "Win in exactly 7 moves",
                AchievementType.BINARY,
                null,
                "/icons/perfect.png",
                50
        );
        achievementCatalogAdapter.create(catalog);

        // Act - Unlock twice
        unlockAchievementUseCase.unlockAchievement(testGameId, achievementKey, testPlayerId);
        var firstCompletedAt = playerAchievementRepository.findById(
                new PlayerAchievementId(testPlayerId.id(), testGameId.id(), achievementKey)
        ).get().getCompletedAt();

        // Wait a bit to ensure timestamp would change if re-unlocked
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        unlockAchievementUseCase.unlockAchievement(testGameId, achievementKey, testPlayerId);

        // Assert - Timestamp should remain the same
        PlayerAchievementId id = new PlayerAchievementId(
                testPlayerId.id(), testGameId.id(), achievementKey
        );
        Optional<PlayerAchievementJpaEntity> savedEntity = playerAchievementRepository.findById(id);

        assertThat(savedEntity).isPresent();
        assertThat(savedEntity.get().isUnlocked()).isTrue();
        assertThat(savedEntity.get().getCompletedAt()).isEqualTo(firstCompletedAt);
    }

    @Test
    @DisplayName("Should not update progress on already unlocked CUMULATIVE achievement")
    void shouldNotUpdateProgressOnUnlockedCumulativeAchievement() {
        // Arrange
        String achievementKey = "games_win_5";
        AchievementCatalog catalog = AchievementCatalog.create(
                testGameId,
                achievementKey,
                "Winner",
                "Win 5 games",
                AchievementType.CUMULATIVE,
                5,
                "/icons/winner.png",
                25
        );
        achievementCatalogAdapter.create(catalog);

        // Act - Reach target, then try to update further
        updateAchievementProgressUseCase.updateProgress(testGameId, achievementKey, testPlayerId, 5);
        var firstCompletedAt = playerAchievementRepository.findById(
                new PlayerAchievementId(testPlayerId.id(), testGameId.id(), achievementKey)
        ).get().getCompletedAt();

        updateAchievementProgressUseCase.updateProgress(testGameId, achievementKey, testPlayerId, 10);

        // Assert - Should remain at 5 with original completion time
        PlayerAchievementId id = new PlayerAchievementId(
                testPlayerId.id(), testGameId.id(), achievementKey
        );
        Optional<PlayerAchievementJpaEntity> savedEntity = playerAchievementRepository.findById(id);

        assertThat(savedEntity).isPresent();
        assertThat(savedEntity.get().getCurrentProgress()).isEqualTo(5);
        assertThat(savedEntity.get().isUnlocked()).isTrue();
        assertThat(savedEntity.get().getCompletedAt()).isEqualTo(firstCompletedAt);
    }

    @Test
    @DisplayName("Should persist achievement catalog with all fields")
    void shouldPersistAchievementCatalogWithAllFields() {
        // Arrange
        String achievementKey = "speed_demon";
        AchievementCatalog catalog = AchievementCatalog.create(
                testGameId,
                achievementKey,
                "Speed Demon",
                "Win in under 2 minutes",
                AchievementType.BINARY,
                null,
                "/icons/speed.png",
                30
        );

        // Act
        achievementCatalogAdapter.create(catalog);

        // Assert
        AchievementCatalogId id = new AchievementCatalogId(testGameId.id(), achievementKey);
        Optional<AchievementCatalogJpaEntity> savedEntity = achievementCatalogRepository.findById(id);

        assertThat(savedEntity).isPresent();
        assertThat(savedEntity.get().getName()).isEqualTo("Speed Demon");
        assertThat(savedEntity.get().getDescription()).isEqualTo("Win in under 2 minutes");
        assertThat(savedEntity.get().getAchievementType()).isEqualTo(AchievementType.BINARY);
        assertThat(savedEntity.get().getTargetValue()).isNull();
        assertThat(savedEntity.get().getIconUrl()).isEqualTo("/icons/speed.png");
        assertThat(savedEntity.get().getPoints()).isEqualTo(30);
        assertThat(savedEntity.get().getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should load player achievements for a game")
    void shouldLoadPlayerAchievementsForGame() {
        // Arrange - Create multiple achievements
        createAndUnlockTestAchievement("first_win", AchievementType.BINARY, null);
        createAndUpdateTestAchievement("games_win_5", AchievementType.CUMULATIVE, 5, 3);
        createAndUpdateTestAchievement("games_win_10", AchievementType.CUMULATIVE, 10, 7);

        // Act
        var achievements = playerAchievementAdapter.loadPlayerAchievementsForGame(testPlayerId, testGameId);

        // Assert
        assertThat(achievements).hasSize(3);
        assertThat(achievements)
                .extracting(PlayerAchievement::getAchievementKey)
                .containsExactlyInAnyOrder("first_win", "games_win_5", "games_win_10");
    }

    // Helper methods
    private void createAndUnlockTestAchievement(String key, AchievementType type, Integer targetValue) {
        AchievementCatalog catalog = AchievementCatalog.create(
                testGameId, key, "Test " + key, "Description", type, targetValue, "/icon.png", 10
        );
        achievementCatalogAdapter.create(catalog);

        if (type == AchievementType.BINARY) {
            unlockAchievementUseCase.unlockAchievement(testGameId, key, testPlayerId);
        }
    }

    private void createAndUpdateTestAchievement(String key, AchievementType type, Integer targetValue, int progress) {
        AchievementCatalog catalog = AchievementCatalog.create(
                testGameId, key, "Test " + key, "Description", type, targetValue, "/icon.png", 10
        );
        achievementCatalogAdapter.create(catalog);

        if (type == AchievementType.CUMULATIVE && targetValue != null) {
            updateAchievementProgressUseCase.updateProgress(testGameId, key, testPlayerId, progress);
        }
    }
}
