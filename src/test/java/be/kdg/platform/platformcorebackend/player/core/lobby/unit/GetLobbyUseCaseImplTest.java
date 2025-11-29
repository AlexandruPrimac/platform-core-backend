package be.kdg.platform.platformcorebackend.player.core.lobby.unit;

import be.kdg.platform.platformcorebackend.player.core.lobby.GetLobbyUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.fixtures.LobbyFixtures;
import be.kdg.platform.platformcorebackend.player.port.out.lobby.LoadLobbyPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link GetLobbyUseCaseImpl}.
 *
 * <p>
 * These tests verify the query logic for retrieving lobbies.
 * Since this is a simple read operation with minimal logic,
 * only unit tests are needed (no integration tests required).
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GetLobbyUseCase - Unit Tests")
class GetLobbyUseCaseImplTest {

    @Mock
    private LoadLobbyPort loadLobbyPort;

    @InjectMocks
    private GetLobbyUseCaseImpl getLobbyUseCase;

    @Test
    @DisplayName("Should return lobby when it exists")
    void shouldReturnLobby_WhenItExists() {
        // Arrange
        LobbyId lobbyId = new LobbyId(UUID.randomUUID());
        Lobby expectedLobby = LobbyFixtures.waitingForPlayerLobby();

        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(expectedLobby));

        // Act
        Optional<Lobby> result = getLobbyUseCase.getLobby(lobbyId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(expectedLobby);

        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
    }

    @Test
    @DisplayName("Should return empty Optional when lobby does not exist")
    void shouldReturnEmpty_WhenLobbyDoesNotExist() {
        // Arrange
        LobbyId lobbyId = new LobbyId(UUID.randomUUID());

        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.empty());

        // Act
        Optional<Lobby> result = getLobbyUseCase.getLobby(lobbyId);

        // Assert
        assertThat(result).isEmpty();

        verify(loadLobbyPort, times(1)).loadById(lobbyId.id());
    }

    @Test
    @DisplayName("Should handle multiple calls with same lobby ID")
    void shouldHandleMultipleCalls_WithSameLobbyId() {
        // Arrange
        LobbyId lobbyId = new LobbyId(UUID.randomUUID());
        Lobby lobby = LobbyFixtures.defaultLobby();

        when(loadLobbyPort.loadById(lobbyId.id())).thenReturn(Optional.of(lobby));

        // Act
        Optional<Lobby> result1 = getLobbyUseCase.getLobby(lobbyId);
        Optional<Lobby> result2 = getLobbyUseCase.getLobby(lobbyId);

        // Assert
        assertThat(result1).isPresent();
        assertThat(result2).isPresent();
        assertThat(result1.get()).isEqualTo(result2.get());

        verify(loadLobbyPort, times(2)).loadById(lobbyId.id());
    }

    @Test
    @DisplayName("Should handle different lobby IDs independently")
    void shouldHandleDifferentLobbyIds_Independently() {
        // Arrange
        LobbyId lobbyId1 = new LobbyId(UUID.randomUUID());
        LobbyId lobbyId2 = new LobbyId(UUID.randomUUID());

        Lobby lobby1 = LobbyFixtures.waitingForPlayerLobby();
        Lobby lobby2 = LobbyFixtures.readyToStartLobby();

        when(loadLobbyPort.loadById(lobbyId1.id())).thenReturn(Optional.of(lobby1));
        when(loadLobbyPort.loadById(lobbyId2.id())).thenReturn(Optional.of(lobby2));

        // Act
        Optional<Lobby> result1 = getLobbyUseCase.getLobby(lobbyId1);
        Optional<Lobby> result2 = getLobbyUseCase.getLobby(lobbyId2);

        // Assert
        assertThat(result1).isPresent();
        assertThat(result2).isPresent();
        assertThat(result1.get()).isEqualTo(lobby1);
        assertThat(result2.get()).isEqualTo(lobby2);

        verify(loadLobbyPort, times(1)).loadById(lobbyId1.id());
        verify(loadLobbyPort, times(1)).loadById(lobbyId2.id());
    }
}