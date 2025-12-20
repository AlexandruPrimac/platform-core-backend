package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.in.basket.clear.ClearBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ClearBasketUseCaseImplTest {

    private LoadBasketPort loadBasketPort;
    private UpdateBasketPort updateBasketPort;
    private ClearBasketUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        loadBasketPort = mock(LoadBasketPort.class);
        updateBasketPort = mock(UpdateBasketPort.class);

        useCase = new ClearBasketUseCaseImpl(
                loadBasketPort,
                updateBasketPort
        );
    }

    @Test
    void handle_shouldClearAllItemsAndUpdateBasket() {
        // Arrange
        BasketId basketId = BasketId.create();
        ClearBasketCommand command = new ClearBasketCommand(basketId);

        Basket basket = new Basket(basketId);
        basket.addItem(new BasketItem(new GameId(UUID.randomUUID()), "Chess", BigDecimal.TEN, "test.png"));

        when(loadBasketPort.load(basketId)).thenReturn(basket);

        ArgumentCaptor<Basket> captor = ArgumentCaptor.forClass(Basket.class);

        // Act
        useCase.handle(command);

        // Assert
        verify(updateBasketPort).update(captor.capture());

        Basket updated = captor.getValue();

        assertThat(updated.getItems()).isEmpty();
        assertThat(updated.getTotalPrice().amount()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void handle_shouldWorkWhenBasketIsAlreadyEmpty() {
        // Arrange
        BasketId basketId = BasketId.create();
        ClearBasketCommand command = new ClearBasketCommand(basketId);

        Basket basket = new Basket(basketId); // empty

        when(loadBasketPort.load(basketId)).thenReturn(basket);

        // Act
        useCase.handle(command);

        // Assert
        assertThat(basket.getItems()).isEmpty();
        assertThat(basket.getTotalPrice().amount()).isEqualTo(BigDecimal.ZERO);

        verify(updateBasketPort).update(basket);
    }
}
