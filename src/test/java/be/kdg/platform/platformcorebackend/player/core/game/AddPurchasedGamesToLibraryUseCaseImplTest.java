package be.kdg.platform.platformcorebackend.player.core.game;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.PlayerGameLibrary;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.game.addPurschasedGamesToLibrary.AddPurchasedGamesToLibraryCommand;
import be.kdg.platform.platformcorebackend.player.port.out.library.CreatePlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.LoadPlayerLibraryPort;
import be.kdg.platform.platformcorebackend.player.port.out.library.UpdatePlayerLibraryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AddPurchasedGamesToLibraryUseCaseImpl}.
 * <p>
 * Tests verify that purchased games are correctly added to player libraries,
 * including scenarios for existing and new libraries.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AddPurchasedGamesToLibraryUseCase Tests")
class AddPurchasedGamesToLibraryUseCaseImplTest {

    @Mock
    private LoadPlayerLibraryPort loadLibraryPort;

    @Mock
    private UpdatePlayerLibraryPort updateLibraryPort;

    @Mock
    private CreatePlayerLibraryPort createLibraryPort;

    @InjectMocks
    private AddPurchasedGamesToLibraryUseCaseImpl useCase;

    private UUID playerId;
    private UUID gameId1;
    private UUID gameId2;
    private Instant purchaseTime;

    @BeforeEach
    void setUp() {
        playerId = UUID.randomUUID();
        gameId1 = UUID.randomUUID();
        gameId2 = UUID.randomUUID();
        purchaseTime = Instant.now();
    }

    @Test
    @DisplayName("Should add games to existing player library")
    void shouldAddGamesToExistingLibrary() {
        // Arrange
        PlayerId playerIdVO = new PlayerId(playerId);
        PlayerGameLibrary existingLibrary = new PlayerGameLibrary(playerIdVO);

        when(loadLibraryPort.loadLibrary(playerIdVO)).thenReturn(Optional.of(existingLibrary));
        when(updateLibraryPort.updateLibrary(any(PlayerGameLibrary.class))).thenReturn(existingLibrary);

        AddPurchasedGamesToLibraryCommand command = new AddPurchasedGamesToLibraryCommand(
                playerId,
                List.of(gameId1, gameId2),
                purchaseTime
        );

        // Act
        useCase.handle(command);

        // Assert
        verify(loadLibraryPort).loadLibrary(playerIdVO);
        verify(createLibraryPort, never()).createLibrary(any());

        ArgumentCaptor<PlayerGameLibrary> libraryCaptor = ArgumentCaptor.forClass(PlayerGameLibrary.class);
        verify(updateLibraryPort).updateLibrary(libraryCaptor.capture());

        PlayerGameLibrary capturedLibrary = libraryCaptor.getValue();
        assertThat(capturedLibrary.getEntries()).hasSize(2);
        assertThat(capturedLibrary.getEntries()).containsKey(new GameId(gameId1));
        assertThat(capturedLibrary.getEntries()).containsKey(new GameId(gameId2));
    }

    @Test
    @DisplayName("Should create new library when player has no library")
    void shouldCreateNewLibraryWhenPlayerHasNoLibrary() {
        // Arrange
        PlayerId playerIdVO = new PlayerId(playerId);

        when(loadLibraryPort.loadLibrary(playerIdVO)).thenReturn(Optional.empty());
        when(updateLibraryPort.updateLibrary(any(PlayerGameLibrary.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AddPurchasedGamesToLibraryCommand command = new AddPurchasedGamesToLibraryCommand(
                playerId,
                List.of(gameId1),
                purchaseTime
        );

        // Act
        useCase.handle(command);

        // Assert
        verify(loadLibraryPort).loadLibrary(playerIdVO);
        verify(createLibraryPort).createLibrary(playerIdVO);

        ArgumentCaptor<PlayerGameLibrary> libraryCaptor = ArgumentCaptor.forClass(PlayerGameLibrary.class);
        verify(updateLibraryPort).updateLibrary(libraryCaptor.capture());

        PlayerGameLibrary capturedLibrary = libraryCaptor.getValue();
        assertThat(capturedLibrary.getPlayerId()).isEqualTo(playerIdVO);
        assertThat(capturedLibrary.getEntries()).hasSize(1);
        assertThat(capturedLibrary.getEntries()).containsKey(new GameId(gameId1));
    }

    @Test
    @DisplayName("Should add single game to library")
    void shouldAddSingleGameToLibrary() {
        // Arrange
        PlayerId playerIdVO = new PlayerId(playerId);
        PlayerGameLibrary existingLibrary = new PlayerGameLibrary(playerIdVO);

        when(loadLibraryPort.loadLibrary(playerIdVO)).thenReturn(Optional.of(existingLibrary));
        when(updateLibraryPort.updateLibrary(any(PlayerGameLibrary.class))).thenReturn(existingLibrary);

        AddPurchasedGamesToLibraryCommand command = new AddPurchasedGamesToLibraryCommand(
                playerId,
                List.of(gameId1),
                purchaseTime
        );

        // Act
        useCase.handle(command);

        // Assert
        ArgumentCaptor<PlayerGameLibrary> libraryCaptor = ArgumentCaptor.forClass(PlayerGameLibrary.class);
        verify(updateLibraryPort).updateLibrary(libraryCaptor.capture());

        PlayerGameLibrary capturedLibrary = libraryCaptor.getValue();
        assertThat(capturedLibrary.getEntries()).hasSize(1);
        assertThat(capturedLibrary.getEntries()).containsKey(new GameId(gameId1));
    }

    @Test
    @DisplayName("Should add multiple games to library")
    void shouldAddMultipleGamesToLibrary() {
        // Arrange
        PlayerId playerIdVO = new PlayerId(playerId);
        PlayerGameLibrary existingLibrary = new PlayerGameLibrary(playerIdVO);
        UUID gameId3 = UUID.randomUUID();

        when(loadLibraryPort.loadLibrary(playerIdVO)).thenReturn(Optional.of(existingLibrary));
        when(updateLibraryPort.updateLibrary(any(PlayerGameLibrary.class))).thenReturn(existingLibrary);

        AddPurchasedGamesToLibraryCommand command = new AddPurchasedGamesToLibraryCommand(
                playerId,
                List.of(gameId1, gameId2, gameId3),
                purchaseTime
        );

        // Act
        useCase.handle(command);

        // Assert
        ArgumentCaptor<PlayerGameLibrary> libraryCaptor = ArgumentCaptor.forClass(PlayerGameLibrary.class);
        verify(updateLibraryPort).updateLibrary(libraryCaptor.capture());

        PlayerGameLibrary capturedLibrary = libraryCaptor.getValue();
        assertThat(capturedLibrary.getEntries()).hasSize(3);
        assertThat(capturedLibrary.getEntries()).containsKeys(
                new GameId(gameId1),
                new GameId(gameId2),
                new GameId(gameId3)
        );
    }

    @Test
    @DisplayName("Should set correct purchase timestamp on games")
    void shouldSetCorrectPurchaseTimestamp() {
        // Arrange
        PlayerId playerIdVO = new PlayerId(playerId);
        PlayerGameLibrary existingLibrary = new PlayerGameLibrary(playerIdVO);
        Instant specificTime = Instant.parse("2025-12-02T12:00:00Z");

        when(loadLibraryPort.loadLibrary(playerIdVO)).thenReturn(Optional.of(existingLibrary));
        when(updateLibraryPort.updateLibrary(any(PlayerGameLibrary.class))).thenReturn(existingLibrary);

        AddPurchasedGamesToLibraryCommand command = new AddPurchasedGamesToLibraryCommand(
                playerId,
                List.of(gameId1),
                specificTime
        );

        // Act
        useCase.handle(command);

        // Assert
        ArgumentCaptor<PlayerGameLibrary> libraryCaptor = ArgumentCaptor.forClass(PlayerGameLibrary.class);
        verify(updateLibraryPort).updateLibrary(libraryCaptor.capture());

        PlayerGameLibrary capturedLibrary = libraryCaptor.getValue();
        GameId gameIdVO = new GameId(gameId1);

        assertThat(capturedLibrary.getEntries().get(gameIdVO).getPurchasedAt())
                .isEqualTo(specificTime);
        assertThat(capturedLibrary.getEntries().get(gameIdVO).isOwned()).isTrue();
    }

    @Test
    @DisplayName("Should verify all port interactions occur in correct order")
    void shouldVerifyPortInteractionsOrder() {
        // Arrange
        PlayerId playerIdVO = new PlayerId(playerId);
        PlayerGameLibrary existingLibrary = new PlayerGameLibrary(playerIdVO);

        when(loadLibraryPort.loadLibrary(playerIdVO)).thenReturn(Optional.of(existingLibrary));
        when(updateLibraryPort.updateLibrary(any(PlayerGameLibrary.class))).thenReturn(existingLibrary);

        AddPurchasedGamesToLibraryCommand command = new AddPurchasedGamesToLibraryCommand(
                playerId,
                List.of(gameId1),
                purchaseTime
        );

        // Act
        useCase.handle(command);

        // Assert - verify order of operations
        var inOrder = inOrder(loadLibraryPort, updateLibraryPort);
        inOrder.verify(loadLibraryPort).loadLibrary(playerIdVO);
        inOrder.verify(updateLibraryPort).updateLibrary(any(PlayerGameLibrary.class));
    }

    @Test
    @DisplayName("Should handle empty game list gracefully")
    void shouldHandleEmptyGameList() {
        // Arrange
        PlayerId playerIdVO = new PlayerId(playerId);
        PlayerGameLibrary existingLibrary = new PlayerGameLibrary(playerIdVO);

        when(loadLibraryPort.loadLibrary(playerIdVO)).thenReturn(Optional.of(existingLibrary));
        when(updateLibraryPort.updateLibrary(any(PlayerGameLibrary.class))).thenReturn(existingLibrary);

        AddPurchasedGamesToLibraryCommand command = new AddPurchasedGamesToLibraryCommand(
                playerId,
                List.of(),
                purchaseTime
        );

        // Act
        useCase.handle(command);

        // Assert
        ArgumentCaptor<PlayerGameLibrary> libraryCaptor = ArgumentCaptor.forClass(PlayerGameLibrary.class);
        verify(updateLibraryPort).updateLibrary(libraryCaptor.capture());

        PlayerGameLibrary capturedLibrary = libraryCaptor.getValue();
        assertThat(capturedLibrary.getEntries()).isEmpty();
    }
}
