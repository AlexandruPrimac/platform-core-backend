package be.kdg.platform.platformcorebackend.player.core.lobby.integration;

import be.kdg.platform.platformcorebackend.player.core.lobby.JoinLobbyUseCaseImpl;
import be.kdg.platform.platformcorebackend.player.domain.aggregate.Lobby;
import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyStatus;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.LobbyId;
import be.kdg.platform.platformcorebackend.player.domain.valueObjects.ids.PlayerId;
import be.kdg.platform.platformcorebackend.player.fixtures.LobbyTestDataHelper;
import be.kdg.platform.platformcorebackend.player.port.in.lobby.JoinLobbyUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for {@link JoinLobbyUseCaseImpl}.
 *
 * <p>
 * These tests verify the complete vertical slice from use case through
 * JPA adapters to an actual PostgreSQL database running in Testcontainers.
 * </p>
 *
 * <p>
 * Test data is created programmatically using {@link LobbyTestDataHelper}
 * to avoid timing issues with Hibernate schema generation.
 * </p>
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Transactional
@DisplayName("JoinLobbyUseCase - Integration Tests")
class JoinLobbyUseCaseImplIntegrationTest {

    @Autowired
    private JoinLobbyUseCase joinLobbyUseCase;

    @Autowired
    private LobbyTestDataHelper testDataHelper;

    private GameId testGameId;
    private PlayerId ownerPlayerId;
    private PlayerId opponentPlayerId;

    @BeforeEach
    void setUp() {
        // Create test IDs for each test
        testGameId = new GameId(UUID.randomUUID());
        ownerPlayerId = new PlayerId(UUID.randomUUID());
        opponentPlayerId = new PlayerId(UUID.randomUUID());
    }

    @Test
    @DisplayName("Should successfully join lobby using real database")
    void shouldJoinLobby_WithRealDatabase() {
        // Arrange: Create a multiplayer lobby waiting for a player
        Lobby createdLobby = testDataHelper.createMultiplayerLobby(testGameId, ownerPlayerId);
        LobbyId lobbyId = createdLobby.getId();

        // Act
        Lobby result = joinLobbyUseCase.joinLobby(lobbyId, opponentPlayerId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(lobbyId);
        assertThat(result.getOpponentPlayerId()).isEqualTo(opponentPlayerId);
        assertThat(result.getStatus()).isEqualTo(LobbyStatus.READY_TO_START);
    }

    @Test
    @DisplayName("Should throw exception when lobby does not exist in database")
    void shouldThrowException_WhenLobbyNotInDatabase() {
        // Arrange
        LobbyId nonExistentLobbyId = new LobbyId(UUID.randomUUID());

        // Act & Assert
        assertThatThrownBy(() -> joinLobbyUseCase.joinLobby(nonExistentLobbyId, opponentPlayerId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Lobby not found");
    }

    @Test
    @DisplayName("Should successfully join lobby by invite code using real database")
    void shouldJoinLobbyByInviteCode_WithRealDatabase() {
        // Arrange: Create a multiplayer lobby with a specific invite code
        String inviteCode = "TEST12";
        Lobby createdLobby = testDataHelper.createMultiplayerLobbyWithCode(testGameId, ownerPlayerId, inviteCode);

        // Act
        Lobby result = joinLobbyUseCase.joinLobbyByInviteCode(inviteCode, opponentPlayerId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getInviteCode()).isEqualTo(inviteCode);
        assertThat(result.getOpponentPlayerId()).isEqualTo(opponentPlayerId);
        assertThat(result.getStatus()).isEqualTo(LobbyStatus.READY_TO_START);
    }

    @Test
    @DisplayName("Should throw exception when invite code does not exist in database")
    void shouldThrowException_WhenInviteCodeNotInDatabase() {
        // Arrange
        String invalidCode = "NONEXIST";

        // Act & Assert
        assertThatThrownBy(() -> joinLobbyUseCase.joinLobbyByInviteCode(invalidCode, opponentPlayerId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Lobby not found for invite code");
    }

    @Test
    @DisplayName("Should prevent owner from joining their own lobby")
    void shouldPreventOwnerFromJoiningOwnLobby() {
        // Arrange: Create a multiplayer lobby
        Lobby createdLobby = testDataHelper.createMultiplayerLobby(testGameId, ownerPlayerId);
        LobbyId lobbyId = createdLobby.getId();

        // Act & Assert
        assertThatThrownBy(() -> joinLobbyUseCase.joinLobby(lobbyId, ownerPlayerId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Owner cannot join the lobby as opponent");
    }

    @Test
    @DisplayName("Should prevent joining lobby that already has two players")
    void shouldPreventJoiningFullLobby() {
        // Arrange: Create a full lobby (owner + opponent)
        PlayerId existingOpponent = new PlayerId(UUID.randomUUID());
        Lobby fullLobby = testDataHelper.createFullLobby(testGameId, ownerPlayerId, existingOpponent);
        LobbyId lobbyId = fullLobby.getId();

        // Try to add a third player
        PlayerId thirdPlayer = new PlayerId(UUID.randomUUID());

        // Act & Assert
        assertThatThrownBy(() -> joinLobbyUseCase.joinLobby(lobbyId, thirdPlayer))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Lobby already has two players");
    }

    @Test
    @DisplayName("Should prevent joining lobby that is not in MULTIPLAYER mode")
    void shouldPreventJoiningAiLobby() {
        // Arrange: Create AI lobby
        Lobby aiLobby = testDataHelper.createAiLobby(testGameId, ownerPlayerId);
        LobbyId lobbyId = aiLobby.getId();

        // Act & Assert
        assertThatThrownBy(() -> joinLobbyUseCase.joinLobby(lobbyId, opponentPlayerId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot join a lobby that is not in MULTIPLAYER mode");
    }
}