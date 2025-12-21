package be.kdg.platform.platformcorebackend.player.achievement;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.core.achievement.UpdateAchievementProgressUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.game.AchievementCatalog;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerAchievement;
import be.kdg.platform.platformcorebackend.player.domain.enums.AchievementType;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.CreatePlayerAchievementPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.catalog.LoadAchievementCatalogPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.LoadPlayerAchievementPort;
import be.kdg.platform.platformcorebackend.player.port.out.achievement.player.UpdatePlayerAchievementPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UpdateAchievementProgressUseCase - Unit Tests")
class UpdateAchievementProgressUseCaseTest {

    @Mock
    private LoadAchievementCatalogPort loadAchievementCatalogPort;

    @Mock
    private LoadPlayerAchievementPort loadPlayerAchievementPort;

    @Mock
    private CreatePlayerAchievementPort createPlayerAchievementPort;

    @Mock
    private UpdatePlayerAchievementPort updatePlayerAchievementPort;

    @InjectMocks
    private UpdateAchievementProgressUseCaseImpl updateAchievementProgressUseCase;

    private GameId gameId;
    private PlayerId playerId;
    private String achievementKey;

    @BeforeEach
    void setUp() {
        gameId = new GameId(UUID.randomUUID());
        playerId = new PlayerId(UUID.randomUUID());
        achievementKey = "games_win_5";
    }

    @Test
    @DisplayName("Should create new progress record for CUMULATIVE achievement")
    void shouldCreateNewProgressRecord() {
        // Arrange
        AchievementCatalog catalog = AchievementCatalog.create(
                gameId, achievementKey, "Win 5", "Win 5 games",
                AchievementType.CUMULATIVE, 5, "/icon.png", 25
        );

        when(loadAchievementCatalogPort.loadAchievement(gameId, achievementKey))
                .thenReturn(Optional.of(catalog));
        when(loadPlayerAchievementPort.loadPlayerAchievement(playerId, gameId, achievementKey))
                .thenReturn(Optional.empty());
        when(createPlayerAchievementPort.create(any(PlayerAchievement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        updateAchievementProgressUseCase.updateProgress(gameId, achievementKey, playerId, 3);

        // Assert
        ArgumentCaptor<PlayerAchievement> captor = ArgumentCaptor.forClass(PlayerAchievement.class);
        verify(createPlayerAchievementPort).create(captor.capture());

        PlayerAchievement created = captor.getValue();
        assertThat(created.getCurrentProgress()).isEqualTo(3);
        assertThat(created.isUnlocked()).isFalse();
        assertThat(created.getCompletedAt()).isNull();
    }

    @Test
    @DisplayName("Should unlock when progress reaches target")
    void shouldUnlockWhenTargetReached() {
        // Arrange
        AchievementCatalog catalog = AchievementCatalog.create(
                gameId, achievementKey, "Win 5", "Win 5 games",
                AchievementType.CUMULATIVE, 5, "/icon.png", 25
        );

        when(loadAchievementCatalogPort.loadAchievement(gameId, achievementKey))
                .thenReturn(Optional.of(catalog));
        when(loadPlayerAchievementPort.loadPlayerAchievement(playerId, gameId, achievementKey))
                .thenReturn(Optional.empty());
        when(createPlayerAchievementPort.create(any(PlayerAchievement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        updateAchievementProgressUseCase.updateProgress(gameId, achievementKey, playerId, 5);

        // Assert
        ArgumentCaptor<PlayerAchievement> captor = ArgumentCaptor.forClass(PlayerAchievement.class);
        verify(createPlayerAchievementPort).create(captor.capture());

        PlayerAchievement created = captor.getValue();
        assertThat(created.getCurrentProgress()).isEqualTo(5);
        assertThat(created.isUnlocked()).isTrue();
        assertThat(created.getCompletedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should update existing progress")
    void shouldUpdateExistingProgress() {
        // Arrange
        AchievementCatalog catalog = AchievementCatalog.create(
                gameId, achievementKey, "Win 5", "Win 5 games",
                AchievementType.CUMULATIVE, 5, "/icon.png", 25
        );

        PlayerAchievement existingAchievement = new PlayerAchievement(
                playerId, gameId, achievementKey, 3, null, false
        );

        when(loadAchievementCatalogPort.loadAchievement(gameId, achievementKey))
                .thenReturn(Optional.of(catalog));
        when(loadPlayerAchievementPort.loadPlayerAchievement(playerId, gameId, achievementKey))
                .thenReturn(Optional.of(existingAchievement));
        when(updatePlayerAchievementPort.update(any(PlayerAchievement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        updateAchievementProgressUseCase.updateProgress(gameId, achievementKey, playerId, 4);

        // Assert
        ArgumentCaptor<PlayerAchievement> captor = ArgumentCaptor.forClass(PlayerAchievement.class);
        verify(updatePlayerAchievementPort).update(captor.capture());

        PlayerAchievement updated = captor.getValue();
        assertThat(updated.getCurrentProgress()).isEqualTo(4);
        assertThat(updated.isUnlocked()).isFalse();
    }

    @Test
    @DisplayName("Should throw exception when trying to update BINARY achievement")
    void shouldThrowExceptionWhenUpdatingBinaryAchievement() {
        // Arrange
        AchievementCatalog catalog = AchievementCatalog.create(
                gameId, achievementKey, "First Win", "Win your first game",
                AchievementType.BINARY, null, "/icon.png", 10
        );

        when(loadAchievementCatalogPort.loadAchievement(gameId, achievementKey))
                .thenReturn(Optional.of(catalog));

        // Act & Assert
        assertThatThrownBy(() -> updateAchievementProgressUseCase.updateProgress(gameId, achievementKey, playerId, 5))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Cannot update progress on a BINARY achievement");
    }

    @Test
    @DisplayName("Should throw exception when achievement not found")
    void shouldThrowExceptionWhenAchievementNotFound() {
        // Arrange
        when(loadAchievementCatalogPort.loadAchievement(gameId, achievementKey))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> updateAchievementProgressUseCase.updateProgress(gameId, achievementKey, playerId, 5))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Achievement not found in catalog");
    }
}
