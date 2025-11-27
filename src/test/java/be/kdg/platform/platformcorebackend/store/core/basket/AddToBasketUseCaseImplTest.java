package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.DeveloperId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.in.basket.add.AddToBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.catalog.LoadStoreCatalogPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class AddToBasketUseCaseImplTest {

    private LoadBasketPort loadBasketPort;
    private UpdateBasketPort updateBasketPort;
    private LoadStoreCatalogPort loadStoreCatalogPort;

    private AddToBasketUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        loadBasketPort = mock(LoadBasketPort.class);
        updateBasketPort = mock(UpdateBasketPort.class);
        loadStoreCatalogPort = mock(LoadStoreCatalogPort.class);

        useCase = new AddToBasketUseCaseImpl(
                loadBasketPort,
                updateBasketPort,
                loadStoreCatalogPort
        );
    }

    @Test
    void handle_shouldAddGameToBasket() {
        // Arrange
        BasketId basketId = BasketId.create();
        GameId gameId = new GameId(UUID.randomUUID());
        AddToBasketCommand command = new AddToBasketCommand(basketId, gameId);

        Basket basket = new Basket(basketId);

        StoreCatalogEntry catalogEntry = new StoreCatalogEntry(
                gameId,
                new DeveloperId(UUID.randomUUID()),
                "Chess",
                "Classic strategy game",
                "Rules",
                "icon.png",
                new BigDecimal("9.99"),
                "Strategy"
        );

        when(loadBasketPort.load(basketId)).thenReturn(basket);
        when(loadStoreCatalogPort.findById(gameId)).thenReturn(Optional.of(catalogEntry));

        ArgumentCaptor<Basket> basketCaptor = ArgumentCaptor.forClass(Basket.class);

        // Act
        useCase.handle(command);

        // Assert
        verify(updateBasketPort, times(1)).update(basketCaptor.capture());
        Basket updatedBasket = basketCaptor.getValue();

        assertThat(updatedBasket.getItems()).hasSize(1);
        BasketItem addedItem = updatedBasket.getItems().get(0);

        assertThat(addedItem.getGameId()).isEqualTo(gameId);
        assertThat(addedItem.getName()).isEqualTo("Chess");
        assertThat(addedItem.getPrice()).isEqualTo(new BigDecimal("9.99"));
    }

    @Test
    void handle_shouldThrowExceptionWhenGameNotFoundInCatalog() {
        // Arrange
        BasketId basketId = BasketId.create();
        GameId gameId = new GameId(UUID.randomUUID());
        AddToBasketCommand command = new AddToBasketCommand(basketId, gameId);

        Basket basket = new Basket(basketId);

        when(loadBasketPort.load(basketId)).thenReturn(basket);
        when(loadStoreCatalogPort.findById(gameId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> useCase.handle(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Game not found in catalog");

        verify(updateBasketPort, never()).update(any());
    }

    @Test
    void handle_shouldCallAddItemOnBasket() {
        // Arrange
        BasketId basketId = BasketId.create();
        GameId gameId = new GameId(UUID.randomUUID());
        AddToBasketCommand command = new AddToBasketCommand(basketId, gameId);

        Basket basket = spy(new Basket(basketId));

        StoreCatalogEntry catalogEntry = new StoreCatalogEntry(
                gameId,
                new DeveloperId(UUID.randomUUID()),
                "Monopoly",
                "Board game",
                "Rules",
                "icon2.png",
                new BigDecimal("19.99"),
                "Board Game"
        );

        when(loadBasketPort.load(basketId)).thenReturn(basket);
        when(loadStoreCatalogPort.findById(gameId)).thenReturn(Optional.of(catalogEntry));

        // Act
        useCase.handle(command);

        // Assert
        verify(basket, times(1)).addItem(any(BasketItem.class));
        verify(updateBasketPort, times(1)).update(basket);
    }
}
