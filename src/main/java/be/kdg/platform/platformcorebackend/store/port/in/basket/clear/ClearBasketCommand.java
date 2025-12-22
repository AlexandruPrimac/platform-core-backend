package be.kdg.platform.platformcorebackend.store.port.in.basket.clear;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;

/**
 * Command for clearing all items from a basket.
 */
public record ClearBasketCommand(BasketId basketId) {
}
