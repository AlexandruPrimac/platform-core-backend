package be.kdg.platform.platformcorebackend.store.core;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;
import be.kdg.platform.platformcorebackend.store.port.in.AddToBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.AddToBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddToBasketUseCaseImplementation implements AddToBasketUseCase {

    private static final String CLASS_NAME = AddToBasketUseCaseImplementation.class.getSimpleName();

    private final LoadBasketPort loadBasketPort;
    private final UpdateBasketPort updateBasketPort;

    @Override
    public void handle(AddToBasketCommand command) {
        Basket basket = loadBasketPort.load(command.basketId());
        basket.addItem(new BasketItem(command.gameId(), command.name(), command.price()));
        updateBasketPort.update(basket);
    }

}
