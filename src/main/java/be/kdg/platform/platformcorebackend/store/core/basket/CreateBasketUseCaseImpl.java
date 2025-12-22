package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.port.in.basket.create.CreateBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.CreateBasketPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation for creating a new shopping basket.
 * Delegates persistence to the {@link CreateBasketPort}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateBasketUseCaseImpl implements CreateBasketUseCase {

    private static final String CLASS_NAME = CreateBasketUseCaseImpl.class.getSimpleName();

    /// Ports
    private final CreateBasketPort createBasketPort;

    /**
     * Creates a new basket, persists it, and returns it.
     *
     * @return the newly created {@link Basket}
     */
    @Override
    public Basket handle() {
        log.info("[{}] Starting basket creation process", CLASS_NAME);

        BasketId basketId = BasketId.create();
        log.debug("[{}] Generated new BasketId: {}", CLASS_NAME, basketId);

        Basket basket = new Basket(basketId);
        log.debug("[{}] Basket instance created (status: {}, items: {})",
                CLASS_NAME,
                basket.getStatus(),
                basket.getItems().size());

        createBasketPort.create(basket);
        log.info("[{}] Basket {} persisted successfully", CLASS_NAME, basketId);

        return basket;
    }
}

