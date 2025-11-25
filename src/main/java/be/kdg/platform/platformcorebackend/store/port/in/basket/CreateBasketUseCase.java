package be.kdg.platform.platformcorebackend.store.port.in.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;

public interface CreateBasketUseCase {
    Basket handle();
}
