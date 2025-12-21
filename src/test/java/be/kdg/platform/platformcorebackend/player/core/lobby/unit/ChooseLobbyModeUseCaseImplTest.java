package be.kdg.platform.platformcorebackend.player.core.lobby.unit;

import be.kdg.platform.platformcorebackend.player.core.lobby.ChooseLobbyModeUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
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
 * Unit tests for {@link ChooseLobbyModeUseCaseImpl}.
 *
 * <p>
 * These tests verify the business logic for choosing and changing lobby modes.
 * All external dependencies are mocked to ensure tests run in isolation.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ChooseLobbyModeUseCase - Unit Tests")
class ChooseLobbyModeUseCaseImplTest {

    @Mock
    private LoadLobbyPort loadLobbyPort;

    @Mock
    private UpdateLobbyPort updateLobbyPort;

    @InjectMocks
    private ChooseLobbyModeUseCaseImpl chooseLobbyModeUseCase;

    private LobbyId lobbyId;
    private PlayerId ownerId;
    private PlayerId nonOwnerId;
    private Lobby lobby;

    @BeforeEach
    void setUp() {
        lobbyId = new LobbyId(UUID.randomUUID());
        ownerId = new PlayerId(UUID.randomUUID());
        nonOwnerId = new PlayerId(UUID.randomUUID());

        // Create an open lobby with undecided mode
        lobby = LobbyFixtures.builder()
                .withLobbyId(lobbyId)
                .withOwner(ownerId)
                .withStatus(LobbyStatus.OPEN)
                .withMode(LobbyMode.UNDECIDED)
                .build();
    }

    @Test
    @DisplayName("Should successfully choose AI mode when owner requests it")
    void shouldChooseAiMode_WhenOwnerRequests() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = chooseLobbyModeUseCase.chooseMode(lobbyId, ownerId, "AI");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getMode()).isEqualTo(LobbyMode.AI);
        assertThat(result.getStatus()).isEqualTo(LobbyStatus.READY_TO_START);

        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
        verify(updateLobbyPort, times(1)).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should successfully choose MULTIPLAYER mode when owner requests it")
    void shouldChooseMultiplayerMode_WhenOwnerRequests() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = chooseLobbyModeUseCase.chooseMode(lobbyId, ownerId, "MULTIPLAYER");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getMode()).isEqualTo(LobbyMode.MULTIPLAYER);
        assertThat(result.getStatus()).isEqualTo(LobbyStatus.WAITING_FOR_PLAYER);

        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
        verify(updateLobbyPort, times(1)).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should throw exception when lobby does not exist")
    void shouldThrowException_WhenLobbyDoesNotExist() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> chooseLobbyModeUseCase.chooseMode(lobbyId, ownerId, "AI"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Lobby not found");

        verify(updateLobbyPort, never()).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should throw exception when non-owner tries to choose mode")
    void shouldThrowException_WhenNonOwnerTriesToChooseMode() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));

        // Act & Assert
        assertThatThrownBy(() -> chooseLobbyModeUseCase.chooseMode(lobbyId, nonOwnerId, "AI"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only the owner can choose the mode");

        verify(updateLobbyPort, never()).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should throw exception when mode name is invalid")
    void shouldThrowException_WhenModeNameIsInvalid() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));

        // Act & Assert
        assertThatThrownBy(() -> chooseLobbyModeUseCase.chooseMode(lobbyId, ownerId, "INVALID_MODE"))
                .isInstanceOf(IllegalArgumentException.class);

        verify(updateLobbyPort, never()).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should throw exception when trying to choose UNDECIDED mode")
    void shouldThrowException_WhenChoosingUndecidedMode() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));

        // Act & Assert
        assertThatThrownBy(() -> chooseLobbyModeUseCase.chooseMode(lobbyId, ownerId, "UNDECIDED"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported mode");

        verify(updateLobbyPort, never()).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should allow owner to change mode from AI to MULTIPLAYER")
    void shouldAllowOwnerToChangeMode_FromAiToMultiplayer() {
        // Arrange
        Lobby aiLobby = LobbyFixtures.builder()
                .withLobbyId(lobbyId)
                .withOwner(ownerId)
                .withMode(LobbyMode.AI)
                .withStatus(LobbyStatus.READY_TO_START)
                .build();

        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(aiLobby));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = chooseLobbyModeUseCase.chooseMode(lobbyId, ownerId, "MULTIPLAYER");

        // Assert
        assertThat(result.getMode()).isEqualTo(LobbyMode.MULTIPLAYER);
        assertThat(result.getStatus()).isEqualTo(LobbyStatus.WAITING_FOR_PLAYER);

        verify(updateLobbyPort, times(1)).update(any(Lobby.class));
    }

    @Test
    @DisplayName("Should allow owner to change mode from MULTIPLAYER to AI")
    void shouldAllowOwnerToChangeMode_FromMultiplayerToAi() {
        // Arrange
        Lobby multiplayerLobby = LobbyFixtures.builder()
                .withLobbyId(lobbyId)
                .withOwner(ownerId)
                .withMode(LobbyMode.MULTIPLAYER)
                .withStatus(LobbyStatus.WAITING_FOR_PLAYER)
                .build();

        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(multiplayerLobby));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = chooseLobbyModeUseCase.chooseMode(lobbyId, ownerId, "AI");

        // Assert
        assertThat(result.getMode()).isEqualTo(LobbyMode.AI);
        assertThat(result.getStatus()).isEqualTo(LobbyStatus.READY_TO_START);

        verify(updateLobbyPort, times(1)).update(any(Lobby.class));
    }
}