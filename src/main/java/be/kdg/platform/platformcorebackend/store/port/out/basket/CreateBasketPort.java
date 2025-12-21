package be.kdg.platform.platformcorebackend.store.port.out.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
/**
 * Port interface for create basket operations.
 */
public interface CreateBasketPort {
    void create(Basket basket);
}
