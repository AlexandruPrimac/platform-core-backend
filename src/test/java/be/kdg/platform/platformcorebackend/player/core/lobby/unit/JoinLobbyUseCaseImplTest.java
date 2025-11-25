package be.kdg.platform.platformcorebackend.player.core.lobby.unit;

import be.kdg.platform.platformcorebackend.player.adapter.out.lobby.LobbySocketPublisher;
import be.kdg.platform.platformcorebackend.player.adapter.out.lobby.dto.LobbyEvent;
import be.kdg.platform.platformcorebackend.player.core.lobby.JoinLobbyUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.fixtures.LobbyFixtures;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LoadLobbyPort;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.UpdateLobbyPort;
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

/**
 * Unit tests for {@link JoinLobbyUseCaseImpl}.
 *
 * <p>
 * These tests verify the business logic and orchestration of the join lobby use case
 * by mocking all external dependencies (ports). No database or WebSocket infrastructure
 * is involved.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JoinLobbyUseCase - Unit Tests")
class JoinLobbyUseCaseImplTest {

    @Mock
    private LoadLobbyPort loadLobbyPort;

    @Mock
    private UpdateLobbyPort updateLobbyPort;

    @Mock
    private LobbySocketPublisher lobbySocketPublisher;

    @InjectMocks
    private JoinLobbyUseCaseImpl joinLobbyUseCase;

    private LobbyId lobbyId;
    private PlayerId ownerId;
    private PlayerId opponentId;
    private GameId gameId;
    private Lobby lobby;

    @BeforeEach
    void setUp() {
        // Arrange: Create test data using proper value object constructors
        lobbyId = new LobbyId(UUID.randomUUID());
        ownerId = new PlayerId(UUID.randomUUID());
        opponentId = new PlayerId(UUID.randomUUID());
        gameId = new GameId(UUID.randomUUID());

        // Create a multiplayer lobby waiting for a player (using fixtures)
        lobby = LobbyFixtures.builder()
                .withLobbyId(lobbyId)
                .withGameId(gameId)
                .withOwner(ownerId)
                .withMode(LobbyMode.MULTIPLAYER)
                .withStatus(LobbyStatus.WAITING_FOR_PLAYER)
                .withOpponent(null)
                .build();
    }

    @Test
    @DisplayName("Should successfully join lobby when lobby exists and has space")
    void shouldJoinLobby_WhenLobbyExistsAndHasSpace() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = joinLobbyUseCase.joinLobby(lobbyId, opponentId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getOpponentPlayerId()).isEqualTo(opponentId);
        assertThat(result.getStatus()).isEqualTo(LobbyStatus.READY_TO_START);

        // Verify interactions
        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
        verify(updateLobbyPort, times(1)).update(any(Lobby.class));
        verify(lobbySocketPublisher, times(1)).publish(any(LobbyEvent.class));
    }

    @Test
    @DisplayName("Should throw exception when lobby does not exist")
    void shouldThrowException_WhenLobbyDoesNotExist() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> joinLobbyUseCase.joinLobby(lobbyId, opponentId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Lobby not found");

        // Verify no updates or events published
        verify(updateLobbyPort, never()).update(any(Lobby.class));
        verify(lobbySocketPublisher, never()).publish(any(LobbyEvent.class));
    }

    @Test
    @DisplayName("Should publish correct LobbyEvent after successful join")
    void shouldPublishCorrectEvent_AfterSuccessfulJoin() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ArgumentCaptor<LobbyEvent> eventCaptor = ArgumentCaptor.forClass(LobbyEvent.class);

        // Act
        joinLobbyUseCase.joinLobby(lobbyId, opponentId);

        // Assert
        verify(lobbySocketPublisher, times(1)).publish(eventCaptor.capture());

        LobbyEvent publishedEvent = eventCaptor.getValue();
        assertThat(publishedEvent.lobbyId()).isEqualTo(lobbyId.id().toString());
        assertThat(publishedEvent.status()).isEqualTo(LobbyStatus.READY_TO_START);
        assertThat(publishedEvent.ownerPlayerId()).isEqualTo(ownerId.id());
        assertThat(publishedEvent.opponentPlayerId()).isEqualTo(opponentId.id());
    }

    @Test
    @DisplayName("Should successfully join lobby by invite code when lobby exists")
    void shouldJoinLobbyByInviteCode_WhenLobbyExists() {
        // Arrange
        String inviteCode = "TEST12";
        Lobby lobbyWithCode = LobbyFixtures.builder()
                .withGameId(gameId)
                .withOwner(ownerId)
                .withMode(LobbyMode.MULTIPLAYER)
                .withStatus(LobbyStatus.WAITING_FOR_PLAYER)
                .withInviteCode(inviteCode)
                .build();

        when(loadLobbyPort.loadByInviteCode(inviteCode)).thenReturn(Optional.of(lobbyWithCode));
        when(updateLobbyPort.update(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lobby result = joinLobbyUseCase.joinLobbyByInviteCode(inviteCode, opponentId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getOpponentPlayerId()).isEqualTo(opponentId);

        verify(loadLobbyPort, times(1)).loadByInviteCode(inviteCode);
        verify(updateLobbyPort, times(1)).update(any(Lobby.class));
        verify(lobbySocketPublisher, times(1)).publish(any(LobbyEvent.class));
    }

    @Test
    @DisplayName("Should throw exception when invite code is invalid")
    void shouldThrowException_WhenInviteCodeIsInvalid() {
        // Arrange
        String invalidCode = "INVALID";
        when(loadLobbyPort.loadByInviteCode(invalidCode)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> joinLobbyUseCase.joinLobbyByInviteCode(invalidCode, opponentId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Lobby not found for invite code");

        verify(updateLobbyPort, never()).update(any(Lobby.class));
        verify(lobbySocketPublisher, never()).publish(any(LobbyEvent.class));
    }

    @Test
    @DisplayName("Should throw exception when owner tries to join their own lobby")
    void shouldThrowException_WhenOwnerTriesToJoinOwnLobby() {
        // Arrange
        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));

        // Act & Assert
        assertThatThrownBy(() -> joinLobbyUseCase.joinLobby(lobbyId, ownerId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Owner cannot join the lobby as opponent");

        verify(updateLobbyPort, never()).update(any(Lobby.class));
        verify(lobbySocketPublisher, never()).publish(any(LobbyEvent.class));
    }

    @Test
    @DisplayName("Should throw exception when lobby is not in MULTIPLAYER mode")
    void shouldThrowException_WhenLobbyIsNotInMultiplayerMode() {
        // Arrange
        Lobby aiLobby = LobbyFixtures.builder()
                .withLobbyId(lobbyId)
                .withGameId(gameId)
                .withOwner(ownerId)
                .withMode(LobbyMode.AI)
                .withStatus(LobbyStatus.READY_TO_START)
                .build();

        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(aiLobby));

        // Act & Assert
        assertThatThrownBy(() -> joinLobbyUseCase.joinLobby(lobbyId, opponentId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot join a lobby that is not in MULTIPLAYER mode");

        verify(updateLobbyPort, never()).update(any(Lobby.class));
        verify(lobbySocketPublisher, never()).publish(any(LobbyEvent.class));
    }

    @Test
    @DisplayName("Should throw exception when lobby already has two players")
    void shouldThrowException_WhenLobbyAlreadyFull() {
        // Arrange
        PlayerId existingOpponent = new PlayerId(UUID.randomUUID());
        Lobby fullLobby = LobbyFixtures.builder()
                .withLobbyId(lobbyId)
                .withGameId(gameId)
                .withOwner(ownerId)
                .withOpponent(existingOpponent)
                .withMode(LobbyMode.MULTIPLAYER)
                .withStatus(LobbyStatus.READY_TO_START)
                .build();

        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(fullLobby));

        // Act & Assert
        assertThatThrownBy(() -> joinLobbyUseCase.joinLobby(lobbyId, opponentId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Lobby already has two players");

        verify(updateLobbyPort, never()).update(any(Lobby.class));
        verify(lobbySocketPublisher, never()).publish(any(LobbyEvent.class));
    }
}