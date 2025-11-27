package be.kdg.platform.platformcorebackend.store.port.in.basket.create;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;

public interface CreateBasketUseCase {
    Basket handle();
}
