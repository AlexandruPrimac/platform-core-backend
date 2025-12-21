package be.kdg.platform.platformcorebackend.store.port.in.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;

import java.util.UUID;

/**
 * Use case for retrieving a basket by its ID.
 */
public interface GetBasketUseCase {
    Basket handle(UUID basketId);
}
