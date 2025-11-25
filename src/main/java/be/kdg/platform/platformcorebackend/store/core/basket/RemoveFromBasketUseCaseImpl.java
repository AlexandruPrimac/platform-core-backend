package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.port.in.basket.RemoveFromBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.basket.RemoveFromBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RemoveFromBasketUseCaseImpl implements RemoveFromBasketUseCase {
    private final LoadBasketPort loadBasketPort;
    private final UpdateBasketPort updateBasketPort;


    @Override
    public void handle(RemoveFromBasketCommand command) {

        Basket basket = loadBasketPort.load(command.basketId());

        basket.removeItem(command.gameId());

        basket.recalculateTotal();

        updateBasketPort.update(basket);
    }
}
