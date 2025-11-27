package be.kdg.platform.platformcorebackend.store.port.in.basket.clear;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;

public record ClearBasketCommand(BasketId basketId) {
}
