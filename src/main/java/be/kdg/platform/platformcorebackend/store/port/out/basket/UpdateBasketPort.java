package be.kdg.platform.platformcorebackend.store.port.out.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
/**
 * Port interface for update basket operations.
 */

public interface UpdateBasketPort {
    void update(Basket basket);
}
