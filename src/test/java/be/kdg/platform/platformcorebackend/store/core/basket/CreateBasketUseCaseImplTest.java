package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.enums.BasketStatus;
import be.kdg.platform.platformcorebackend.store.port.out.basket.CreateBasketPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CreateBasketUseCaseImplTest {

    private CreateBasketPort createBasketPort;
    private CreateBasketUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        createBasketPort = mock(CreateBasketPort.class);
        useCase = new CreateBasketUseCaseImpl(createBasketPort);
    }

    @Test
    void handle_shouldCreateAndPersistNewBasket() {
        // Arrange
        ArgumentCaptor<Basket> basketCaptor = ArgumentCaptor.forClass(Basket.class);

        // Act
        Basket result = useCase.handle();

        // Assert
        verify(createBasketPort, times(1)).create(basketCaptor.capture());
        Basket persistedBasket = basketCaptor.getValue();

        // validate outgoing basket
        assertThat(persistedBasket).isNotNull();
        assertThat(persistedBasket.getId()).isNotNull();
        assertThat(persistedBasket.getItems()).isEmpty();
        assertThat(persistedBasket.getStatus()).isEqualTo(BasketStatus.OPEN);

        // validate returned basket
        assertThat(result.getId()).isEqualTo(persistedBasket.getId());
        assertThat(result.getStatus()).isEqualTo(BasketStatus.OPEN);
    }

    @Test
    void handle_shouldReturnNewBasketInstance() {
        // Act
        Basket basket = useCase.handle();

        // Assert
        assertThat(basket).isNotNull();
        assertThat(basket.getId()).isNotNull();
        assertThat(basket.getItems()).isEmpty();
    }
}
