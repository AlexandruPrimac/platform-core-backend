package be.kdg.platform.platformcorebackend.store.port.out.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;

public interface CreateBasketPort {
    void create(Basket basket);
}
