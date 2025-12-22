package be.kdg.platform.platformcorebackend.player.achievement;

import be.kdg.platform.platformcorebackend.common.domain.exceptions.DomainException;
import be.kdg.platform.platformcorebackend.player.core.achievement.UnlockAchievementUseCaseImpl;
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
@DisplayName("UnlockAchievementUseCase - Unit Tests")
class UnlockAchievementUseCaseTest {

    @Mock
    private LoadAchievementCatalogPort loadAchievementCatalogPort;

    @Mock
    private LoadPlayerAchievementPort loadPlayerAchievementPort;

    @Mock
    private CreatePlayerAchievementPort createPlayerAchievementPort;

    @Mock
    private UpdatePlayerAchievementPort updatePlayerAchievementPort;

    @InjectMocks
    private UnlockAchievementUseCaseImpl unlockAchievementUseCase;

    private GameId gameId;
    private PlayerId playerId;
    private String achievementKey;

    @BeforeEach
    void setUp() {
        gameId = new GameId(UUID.randomUUID());
        playerId = new PlayerId(UUID.randomUUID());
        achievementKey = "first_win";
    }

    @Test
    @DisplayName("Should unlock new BINARY achievement")
    void shouldUnlockNewBinaryAchievement() {
        // Arrange
        AchievementCatalog catalog = AchievementCatalog.create(
                gameId, achievementKey, "First Win", "Win your first game",
                AchievementType.BINARY, null, "/icon.png", 10
        );

        when(loadAchievementCatalogPort.loadAchievement(gameId, achievementKey))
                .thenReturn(Optional.of(catalog));
        when(loadPlayerAchievementPort.loadPlayerAchievement(playerId, gameId, achievementKey))
                .thenReturn(Optional.empty());
        when(createPlayerAchievementPort.create(any(PlayerAchievement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        unlockAchievementUseCase.unlockAchievement(gameId, achievementKey, playerId);

        // Assert
        ArgumentCaptor<PlayerAchievement> captor = ArgumentCaptor.forClass(PlayerAchievement.class);
        verify(createPlayerAchievementPort).create(captor.capture());

        PlayerAchievement created = captor.getValue();
        assertThat(created.isUnlocked()).isTrue();
        assertThat(created.getCompletedAt()).isNotNull();
        assertThat(created.getCurrentProgress()).isNull();
    }

    @Test
    @DisplayName("Should throw exception when achievement not found in catalog")
    void shouldThrowExceptionWhenAchievementNotFound() {
        // Arrange
        when(loadAchievementCatalogPort.loadAchievement(gameId, achievementKey))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> unlockAchievementUseCase.unlockAchievement(gameId, achievementKey, playerId))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Achievement not found in catalog");
    }

    @Test
    @DisplayName("Should throw exception when trying to unlock CUMULATIVE achievement")
    void shouldThrowExceptionWhenUnlockingCumulativeAchievement() {
        // Arrange
        AchievementCatalog catalog = AchievementCatalog.create(
                gameId, achievementKey, "Win 5", "Win 5 games",
                AchievementType.CUMULATIVE, 5, "/icon.png", 10
        );

        when(loadAchievementCatalogPort.loadAchievement(gameId, achievementKey))
                .thenReturn(Optional.of(catalog));

        // Act & Assert
        assertThatThrownBy(() -> unlockAchievementUseCase.unlockAchievement(gameId, achievementKey, playerId))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Cannot unlock a CUMULATIVE achievement");
    }

    @Test
    @DisplayName("Should not create duplicate when achievement already unlocked")
    void shouldNotCreateDuplicateWhenAlreadyUnlocked() {
        // Arrange
        AchievementCatalog catalog = AchievementCatalog.create(
                gameId, achievementKey, "First Win", "Win your first game",
                AchievementType.BINARY, null, "/icon.png", 10
        );

        PlayerAchievement existingAchievement = PlayerAchievement.create(playerId, gameId, achievementKey);
        existingAchievement.unlock();

        when(loadAchievementCatalogPort.loadAchievement(gameId, achievementKey))
                .thenReturn(Optional.of(catalog));
        when(loadPlayerAchievementPort.loadPlayerAchievement(playerId, gameId, achievementKey))
                .thenReturn(Optional.of(existingAchievement));

        // Act
        unlockAchievementUseCase.unlockAchievement(gameId, achievementKey, playerId);

        // Assert
        verify(createPlayerAchievementPort, never()).create(any());
        verify(updatePlayerAchievementPort, never()).update(any());
    }
}
