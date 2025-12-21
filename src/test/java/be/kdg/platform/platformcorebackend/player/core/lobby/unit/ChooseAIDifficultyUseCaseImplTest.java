package be.kdg.platform.platformcorebackend.player.core.lobby.unit;

import be.kdg.platform.platformcorebackend.player.core.lobby.ChooseAIDifficultyUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.AIDifficulty;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.fixtures.LobbyFixtures;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LoadLobbyPort;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.UpdateLobbyPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ChooseAIDifficultyUseCaseImpl}.
 *
 * <p>
 * These tests verify the business logic for choosing AI difficulty levels.
 * All external dependencies are mocked to ensure tests run in isolation.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ChooseAIDifficultyUseCase - Unit Tests")
class ChooseAIDifficultyUseCaseImplTest {

    @Mock
    private LoadLobbyPort loadLobbyPort;

    @Mock
    private UpdateLobbyPort updateLobbyPort;

    @InjectMocks
    private ChooseAIDifficultyUseCaseImpl chooseAIDifficultyUseCase;

    private LobbyId lobbyId;
    private PlayerId ownerId;
    private PlayerId nonOwnerId;
    private Lobby lobby;

    @BeforeEach
    void setUp() {
        lobbyId = new LobbyId(UUID.randomUUID());
        ownerId = new PlayerId(UUID.randomUUID());
        nonOwnerId = new PlayerId(UUID.randomUUID());

        // Create an AI lobby in ready to start status
        lobby = LobbyFixtures.builder()
                .withLobbyId(lobbyId)
                .withOwner(ownerId)
                .withStatus(LobbyStatus.READY_TO_START)
                .withMode(LobbyMode.AI)
                .build();
    }

    @Test
    @DisplayName("Should successfully choose EASY difficulty when owner requests it")
    void shouldChooseEasyDifficulty_WhenOwnerRequests() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = chooseAIDifficultyUseCase.chooseDifficulty(lobbyId, ownerId, "EASY");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getAidifficulty()).isEqualTo(AIDifficulty.EASY);

        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
        verify(updateLobbyPort, times(1)).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should successfully choose MEDIUM difficulty when owner requests it")
    void shouldChooseMediumDifficulty_WhenOwnerRequests() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = chooseAIDifficultyUseCase.chooseDifficulty(lobbyId, ownerId, "MEDIUM");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getAidifficulty()).isEqualTo(AIDifficulty.MEDIUM);

        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
        verify(updateLobbyPort, times(1)).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should successfully choose HARD difficulty when owner requests it")
    void shouldChooseHardDifficulty_WhenOwnerRequests() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = chooseAIDifficultyUseCase.chooseDifficulty(lobbyId, ownerId, "HARD");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getAidifficulty()).isEqualTo(AIDifficulty.HARD);

        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
        verify(updateLobbyPort, times(1)).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should successfully choose VERY_HARD difficulty when owner requests it")
    void shouldChooseVeryHardDifficulty_WhenOwnerRequests() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = chooseAIDifficultyUseCase.chooseDifficulty(lobbyId, ownerId, "VERY_HARD");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getAidifficulty()).isEqualTo(AIDifficulty.VERY_HARD);

        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
        verify(updateLobbyPort, times(1)).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should throw exception when lobby does not exist")
    void shouldThrowException_WhenLobbyDoesNotExist() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> chooseAIDifficultyUseCase.chooseDifficulty(lobbyId, ownerId, "EASY"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Lobby not found");

        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
        verify(updateLobbyPort, never()).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should throw exception when non-owner tries to choose difficulty")
    void shouldThrowException_WhenNonOwnerTriesToChooseDifficulty() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));

        // Act & Assert
        assertThatThrownBy(() -> chooseAIDifficultyUseCase.chooseDifficulty(lobbyId, nonOwnerId, "EASY"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only the owner can choose the AI difficulty");

        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
        verify(updateLobbyPort, never()).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should throw exception when difficulty name is invalid")
    void shouldThrowException_WhenDifficultyNameIsInvalid() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));

        // Act & Assert
        assertThatThrownBy(() -> chooseAIDifficultyUseCase.chooseDifficulty(lobbyId, ownerId, "INVALID_DIFFICULTY"))
                .isInstanceOf(IllegalArgumentException.class);

        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
        verify(updateLobbyPort, never()).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should allow owner to change difficulty from EASY to HARD")
    void shouldAllowOwnerToChangeDifficulty_FromEasyToHard() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act - First choose EASY
        chooseAIDifficultyUseCase.chooseDifficulty(lobbyId, ownerId, "EASY");

        // Act - Then change to HARD
        Lobby result = chooseAIDifficultyUseCase.chooseDifficulty(lobbyId, ownerId, "HARD");

        // Assert
        assertThat(result.getAidifficulty()).isEqualTo(AIDifficulty.HARD);

        verify(loadLobbyPort, times(2)).loadById(lobbyId.id());
        verify(updateLobbyPort, times(2)).update(any(Lobby.class));
    }
}
