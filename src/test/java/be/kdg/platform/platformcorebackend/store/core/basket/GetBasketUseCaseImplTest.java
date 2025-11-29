package be.kdg.platform.platformcorebackend.store.core.basket;
import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class GetBasketUseCaseImplTest {

    private LoadBasketPort loadBasketPort;
    private GetBasketUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        loadBasketPort = mock(LoadBasketPort.class);
        useCase = new GetBasketUseCaseImpl(loadBasketPort);
    }

    @Test
    void handle_shouldLoadBasketFromPort() {
        // Arrange
        UUID uuid = UUID.randomUUID();
        BasketId expectedId = new BasketId(uuid);

        Basket basket = new Basket(expectedId);

        when(loadBasketPort.load(expectedId)).thenReturn(basket);

        // ArgumentCaptor to check the call
        ArgumentCaptor<BasketId> captor = ArgumentCaptor.forClass(BasketId.class);

        // Act
        Basket result = useCase.handle(uuid);

        // Assert
        verify(loadBasketPort, times(1)).load(captor.capture());
        BasketId usedId = captor.getValue();

        assertThat(usedId).isEqualTo(expectedId);
        assertThat(result).isSameAs(basket);

        verifyNoMoreInteractions(loadBasketPort);
    }
}

