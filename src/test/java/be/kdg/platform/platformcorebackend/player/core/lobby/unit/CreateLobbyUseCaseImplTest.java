package be.kdg.platform.platformcorebackend.player.core.lobby.unit;

import be.kdg.platform.platformcorebackend.player.core.lobby.CreateLobbyUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.lobby.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.CreateLobbyPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CreateLobbyUseCaseImpl}.
 *
 * <p>
 * These tests verify the lobby creation logic by mocking persistence ports.
 * Tests focus on validating that lobbies are created with correct initial state.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CreateLobbyUseCase - Unit Tests")
class CreateLobbyUseCaseImplTest {

    @Mock
    private CreateLobbyPort createLobbyPort;

    @InjectMocks
    private CreateLobbyUseCaseImpl createLobbyUseCase;

    private GameId gameId;
    private PlayerId playerId;

    @BeforeEach
    void setUp() {
        gameId = new GameId(UUID.randomUUID());
        playerId = new PlayerId(UUID.randomUUID());
    }

    @Test
    @DisplayName("Should create lobby with correct initial state")
    void shouldCreateLobby_WithCorrectInitialState() {
        // Arrange
        when(createLobbyPort.create(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = createLobbyUseCase.createLobby(gameId, playerId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getGameId()).isEqualTo(gameId);
        assertThat(result.getOwnerPlayerId()).isEqualTo(playerId);
        assertThat(result.getStatus()).isEqualTo(LobbyStatus.OPEN);
        assertThat(result.getMode()).isEqualTo(LobbyMode.UNDECIDED);
        assertThat(result.getOpponentPlayerId()).isNull();
        assertThat(result.getInviteCode()).isNotNull();
        assertThat(result.getInviteCode()).hasSize(6);

        verify(createLobbyPort, times(1)).create(any(Lobby.class));
    }

    @Test
    @DisplayName("Should generate unique lobby ID")
    void shouldGenerateUniqueLobbyId() {
        // Arrange
        when(createLobbyPort.create(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby lobby1 = createLobbyUseCase.createLobby(gameId, playerId);
        Lobby lobby2 = createLobbyUseCase.createLobby(gameId, playerId);

        // Assert
        assertThat(lobby1.getId()).isNotNull();
        assertThat(lobby2.getId()).isNotNull();
        assertThat(lobby1.getId()).isNotEqualTo(lobby2.getId());
    }

    @Test
    @DisplayName("Should generate unique invite codes")
    void shouldGenerateUniqueInviteCodes() {
        // Arrange
        when(createLobbyPort.create(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby lobby1 = createLobbyUseCase.createLobby(gameId, playerId);
        Lobby lobby2 = createLobbyUseCase.createLobby(gameId, playerId);

        // Assert
        assertThat(lobby1.getInviteCode()).isNotNull();
        assertThat(lobby2.getInviteCode()).isNotNull();
        assertThat(lobby1.getInviteCode()).isNotEqualTo(lobby2.getInviteCode());
    }

    @Test
    @DisplayName("Should pass correct lobby to port")
    void shouldPassCorrectLobbyToPort() {
        // Arrange
        ArgumentCaptor<Lobby> lobbyCaptor = ArgumentCaptor.forClass(Lobby.class);
        when(createLobbyPort.create(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        createLobbyUseCase.createLobby(gameId, playerId);

        // Assert
        verify(createLobbyPort, times(1)).create(lobbyCaptor.capture());

        Lobby capturedLobby = lobbyCaptor.getValue();
        assertThat(capturedLobby.getGameId()).isEqualTo(gameId);
        assertThat(capturedLobby.getOwnerPlayerId()).isEqualTo(playerId);
        assertThat(capturedLobby.getStatus()).isEqualTo(LobbyStatus.OPEN);
        assertThat(capturedLobby.getMode()).isEqualTo(LobbyMode.UNDECIDED);
    }

    @Test
    @DisplayName("Should create lobby for different games")
    void shouldCreateLobby_ForDifferentGames() {
        // Arrange
        GameId game1 = new GameId(UUID.randomUUID());
        GameId game2 = new GameId(UUID.randomUUID());
        when(createLobbyPort.create(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby lobby1 = createLobbyUseCase.createLobby(game1, playerId);
        Lobby lobby2 = createLobbyUseCase.createLobby(game2, playerId);

        // Assert
        assertThat(lobby1.getGameId()).isEqualTo(game1);
        assertThat(lobby2.getGameId()).isEqualTo(game2);
        assertThat(lobby1.getId()).isNotEqualTo(lobby2.getId());
    }

    @Test
    @DisplayName("Should create lobby for different players")
    void shouldCreateLobby_ForDifferentPlayers() {
        // Arrange
        PlayerId player1 = new PlayerId(UUID.randomUUID());
        PlayerId player2 = new PlayerId(UUID.randomUUID());
        when(createLobbyPort.create(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby lobby1 = createLobbyUseCase.createLobby(gameId, player1);
        Lobby lobby2 = createLobbyUseCase.createLobby(gameId, player2);

        // Assert
        assertThat(lobby1.getOwnerPlayerId()).isEqualTo(player1);
        assertThat(lobby2.getOwnerPlayerId()).isEqualTo(player2);
        assertThat(lobby1.getId()).isNotEqualTo(lobby2.getId());
    }

    @Test
    @DisplayName("Should set creation and update timestamps")
    void shouldSetCreationAndUpdateTimestamps() {
        // Arrange
        when(createLobbyPort.create(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = createLobbyUseCase.createLobby(gameId, playerId);

        // Assert
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getUpdatedAt()).isNotNull();
        assertThat(result.getCreatedAt()).isEqualTo(result.getUpdatedAt());
    }
}