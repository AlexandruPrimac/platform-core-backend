package be.kdg.platform.platformcorebackend.gameRegistry.core;

import be.kdg.platform.platformcorebackend.common.events.SpringDomainEventPublisher;
import be.kdg.platform.platformcorebackend.gameRegistry.core.games.UpdateGameStatusUseCaseImpl;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.DeveloperId;
import be.kdg.platform.platformcorebackend.gameRegistry.domain.valueObjects.GameId;
import be.kdg.platform.platformcorebackend.gameRegistry.port.in.game.update.UpdateGameStatusCommand;
import be.kdg.platform.platformcorebackend.gameRegistry.port.out.game.LoadGameRegistryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateGameStatusUseCaseImplTest {

    @Mock
    private LoadGameRegistryPort gameRegistryPort;

    @Mock
    private SpringDomainEventPublisher eventPublisher;

    @InjectMocks
    private UpdateGameStatusUseCaseImpl updateGameStatusUseCase;

    @Test
    void updateStatus_shouldChangeGameStatusAndSave() {
        // Arrange
        UUID gameUuid = UUID.randomUUID();
        GameId gameId = new GameId(gameUuid);
        // Fix: Create a dummy DeveloperId
        DeveloperId devId = new DeveloperId(UUID.randomUUID());

        UpdateGameStatusCommand command = new UpdateGameStatusCommand(gameUuid, GameStatus.DISABLED);

        // Mock existing game
        // Fix: Pass devId instead of null as the second argument
        Game mockGame = new Game(
                gameId,
                devId,
                "Name",
                "Desc",
                "Rules",
                "Genre",
                "Icon",
                BigDecimal.TEN,
                GameStatus.ACTIVE,
                "in",
                "out",
                false,
                "http://localhost:8080"
        );

        when(gameRegistryPort.loadById(gameId)).thenReturn(Optional.of(mockGame));

        // Mock save to return the object passed to it
        when(gameRegistryPort.save(any(Game.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Game result = updateGameStatusUseCase.updateStatus(command);

        // Assert
        assertThat(result.getStatus()).isEqualTo(GameStatus.DISABLED);

        ArgumentCaptor<Game> captor = ArgumentCaptor.forClass(Game.class);
        verify(gameRegistryPort).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(GameStatus.DISABLED);
    }
}