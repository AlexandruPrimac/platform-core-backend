package be.kdg.platform.platformcorebackend.store.port.in.basket.create;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;

/**
 * Use case for creating a new shopping basket.
 */
public interface CreateBasketUseCase {
    Basket handle();
}
