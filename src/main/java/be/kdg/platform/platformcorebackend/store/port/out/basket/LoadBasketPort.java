package be.kdg.platform.platformcorebackend.store.port.out.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
/**
 * Port interface for load basket operations.
 */

public interface LoadBasketPort {
    Basket load(BasketId id);
}
