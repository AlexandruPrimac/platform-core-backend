package be.kdg.platform.platformcorebackend.store.port.in.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;

import java.util.UUID;

public interface GetBasketUseCase {
    Basket handle(UUID basketId);
}
