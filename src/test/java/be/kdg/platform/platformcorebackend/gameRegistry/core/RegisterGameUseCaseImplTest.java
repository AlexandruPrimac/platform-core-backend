package be.kdg.platform.platformcorebackend.gameRegistry.core;

import be.kdg.platform.platformcorebackend.gameRegistry.core.games.RegisterGameUseCaseImpl;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.register.RegisterGameCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.game.LoadGameRegistryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterGameUseCaseImplTest {

    @Mock
    private LoadGameRegistryPort gameRegistryPort;

    @InjectMocks
    private RegisterGameUseCaseImpl registerGameUseCase;

    @Test
    void registerGame_shouldCreateAndSaveDisabledGameWithChannels() {
        // Arrange
        UUID devId = UUID.randomUUID();
        RegisterGameCommand command = new RegisterGameCommand(
                devId,
                "Connect Four",
                "Classic game",
                "Connect 4 to win",
                "Strategy",
                "http://icon.png",
                BigDecimal.TEN,
                "game.connect4.in",
                "game.connect4.out",
                false,
                "http://localhost:8080"
        );

        // Mock the save to return the same game object passed to it
        when(gameRegistryPort.save(any(Game.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Game result = registerGameUseCase.registerGame(command);

        // Assert
        assertThat(result).isNotNull();

        // 1. Verify Basic Info
        assertThat(result.getName()).isEqualTo("Connect Four");
        assertThat(result.getDeveloperId().id()).isEqualTo(devId);
        assertThat(result.getPrice()).isEqualTo(BigDecimal.TEN);

        // 2. Verify Status (Must be DISABLED by default waiting for Admin approval)
        assertThat(result.getStatus()).isEqualTo(GameStatus.DISABLED);

        // 3. Verify Channels
        assertThat(result.getInboundChannel()).isEqualTo("game.connect4.in");
        assertThat(result.getOutboundChannel()).isEqualTo("game.connect4.out");

        // Verify interaction with Port
        ArgumentCaptor<Game> captor = ArgumentCaptor.forClass(Game.class);
        verify(gameRegistryPort).save(captor.capture());

        Game saved = captor.getValue();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(GameStatus.DISABLED);
    }
}