package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.in.basket.remove.RemoveFromBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

class RemoveFromBasketUseCaseImplTest {

    private LoadBasketPort loadBasketPort;
    private UpdateBasketPort updateBasketPort;

    private RemoveFromBasketUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        loadBasketPort = mock(LoadBasketPort.class);
        updateBasketPort = mock(UpdateBasketPort.class);
        useCase = new RemoveFromBasketUseCaseImpl(loadBasketPort, updateBasketPort);
    }

    @Test
    void handle_shouldRemoveItemAndUpdateBasket() {
        // Arrange
        BasketId basketId = BasketId.create();
        GameId gameId = new GameId(UUID.randomUUID());

        RemoveFromBasketCommand command = new RemoveFromBasketCommand(basketId, gameId);

        Basket basket = new Basket(basketId);
        basket.addItem(new BasketItem(gameId, "Chess", new BigDecimal("9.99"), "test.png"));

        when(loadBasketPort.load(basketId)).thenReturn(basket);

        ArgumentCaptor<Basket> captor = ArgumentCaptor.forClass(Basket.class);

        // Act
        useCase.handle(command);

        // Assert
        verify(loadBasketPort).load(basketId);

        assertThat(basket.getItems()).isEmpty();

        verify(updateBasketPort).update(captor.capture());
        Basket updated = captor.getValue();

        assertThat(updated.getItems()).isEmpty();
    }

    @Test
    void handle_shouldThrowWhenItemDoesNotExist() {
        // Arrange
        BasketId basketId = BasketId.create();
        GameId gameId = new GameId(UUID.randomUUID());

        RemoveFromBasketCommand command = new RemoveFromBasketCommand(basketId, gameId);

        Basket basket = new Basket(basketId); // empty basket

        when(loadBasketPort.load(basketId)).thenReturn(basket);

        // Act & Assert
        assertThatThrownBy(() -> useCase.handle(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Game not found in basket");

        verify(updateBasketPort, never()).update(any());
    }
}

