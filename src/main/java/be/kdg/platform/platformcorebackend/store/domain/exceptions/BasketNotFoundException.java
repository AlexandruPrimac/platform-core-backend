package be.kdg.platform.platformcorebackend.store.domain.exceptions;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;

/**
 * Exception thrown when a basket cannot be found by its ID.
 */
public class BasketNotFoundException extends RuntimeException {

    public BasketNotFoundException(BasketId basketId) {
        super("Basket not found with id: " + basketId);
    }
}
