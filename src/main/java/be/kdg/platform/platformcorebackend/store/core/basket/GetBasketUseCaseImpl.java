package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.port.in.basket.GetBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Use case implementation for retrieving a basket by its ID.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetBasketUseCaseImpl implements GetBasketUseCase {

    private final LoadBasketPort loadBasketPort;

    @Override
    public Basket handle(UUID basketId) {
        return loadBasketPort.load(new BasketId(basketId));
    }
}
