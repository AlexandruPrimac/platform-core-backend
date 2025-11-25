package be.kdg.platform.platformcorebackend.player.core.lobby.integration;

import be.kdg.platform.platformcorebackend.player.core.lobby.CreateLobbyUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.CreateLobbyUseCase;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.GetLobbyUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for {@link CreateLobbyUseCaseImpl}.
 *
 * <p>
 * These tests verify lobby creation through the complete vertical slice,
 * including persistence to a real PostgreSQL database running in Testcontainers.
 * </p>
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Transactional
@DisplayName("CreateLobbyUseCase - Integration Tests")
class CreateLobbyUseCaseImplIntegrationTest {

    @Autowired
    private CreateLobbyUseCase createLobbyUseCase;

    @Autowired
    private GetLobbyUseCase getLobbyUseCase;

    private GameId testGameId;
    private PlayerId testPlayerId;

    @BeforeEach
    void setUp() {
        testGameId = new GameId(UUID.randomUUID());
        testPlayerId = new PlayerId(UUID.randomUUID());
    }

    @Test
    @DisplayName("Should create and persist lobby to database")
    void shouldCreateAndPersistLobby() {
        // Act
        Lobby createdLobby = createLobbyUseCase.createLobby(testGameId, testPlayerId);

        // Assert - Verify lobby was created with correct initial state
        assertThat(createdLobby).isNotNull();
        assertThat(createdLobby.getId()).isNotNull();
        assertThat(createdLobby.getGameId()).isEqualTo(testGameId);
        assertThat(createdLobby.getOwnerPlayerId()).isEqualTo(testPlayerId);
        assertThat(createdLobby.getStatus()).isEqualTo(LobbyStatus.OPEN);
        assertThat(createdLobby.getMode()).isEqualTo(LobbyMode.UNDECIDED);
        assertThat(createdLobby.getOpponentPlayerId()).isNull();
        assertThat(createdLobby.getInviteCode()).isNotNull();

        // Assert - Verify lobby can be retrieved from database
        Optional<Lobby> retrievedLobby = getLobbyUseCase.getLobby(createdLobby.getId());
        assertThat(retrievedLobby).isPresent();
        assertThat(retrievedLobby.get().getId()).isEqualTo(createdLobby.getId());
    }

    @Test
    @DisplayName("Should create multiple lobbies with unique IDs and invite codes")
    void shouldCreateMultipleLobbies_WithUniqueIdentifiers() {
        // Arrange
        PlayerId player1 = new PlayerId(UUID.randomUUID());
        PlayerId player2 = new PlayerId(UUID.randomUUID());

        // Act
        Lobby lobby1 = createLobbyUseCase.createLobby(testGameId, player1);
        Lobby lobby2 = createLobbyUseCase.createLobby(testGameId, player2);

        // Assert
        assertThat(lobby1.getId()).isNotEqualTo(lobby2.getId());
        assertThat(lobby1.getInviteCode()).isNotEqualTo(lobby2.getInviteCode());
        assertThat(lobby1.getOwnerPlayerId()).isEqualTo(player1);
        assertThat(lobby2.getOwnerPlayerId()).isEqualTo(player2);

        // Verify both can be retrieved from database
        Optional<Lobby> retrieved1 = getLobbyUseCase.getLobby(lobby1.getId());
        Optional<Lobby> retrieved2 = getLobbyUseCase.getLobby(lobby2.getId());

        assertThat(retrieved1).isPresent();
        assertThat(retrieved2).isPresent();
    }

    @Test
    @DisplayName("Should create lobby with valid 6-character invite code")
    void shouldCreateLobby_WithValidInviteCode() {
        // Act
        Lobby createdLobby = createLobbyUseCase.createLobby(testGameId, testPlayerId);

        // Assert
        assertThat(createdLobby.getInviteCode())
                .isNotNull()
                .hasSize(6)
                .matches("[A-Z0-9]{6}");
    }

    @Test
    @DisplayName("Should set timestamps correctly when creating lobby")
    void shouldSetTimestamps_WhenCreatingLobby() {
        // Act
        Lobby createdLobby = createLobbyUseCase.createLobby(testGameId, testPlayerId);

        // Assert
        assertThat(createdLobby.getCreatedAt()).isNotNull();
        assertThat(createdLobby.getUpdatedAt()).isNotNull();
        assertThat(createdLobby.getCreatedAt()).isEqualTo(createdLobby.getUpdatedAt());
    }
}