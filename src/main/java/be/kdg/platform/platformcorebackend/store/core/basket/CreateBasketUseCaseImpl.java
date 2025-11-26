package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.port.in.basket.CreateBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.CreateBasketPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateBasketUseCaseImpl implements CreateBasketUseCase {

    private final CreateBasketPort createBasketPort;

    @Override
    public Basket handle() {
        log.info("Creating a basket");
        Basket basket = new Basket(BasketId.create());
        createBasketPort.create(basket);
        log.info("Basket created");
        return basket;
    }
}
