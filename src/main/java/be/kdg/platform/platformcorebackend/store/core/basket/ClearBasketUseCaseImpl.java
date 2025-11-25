package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.port.in.basket.ClearBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.basket.ClearBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClearBasketUseCaseImpl implements ClearBasketUseCase {

    private final LoadBasketPort loadBasketPort;
    private final UpdateBasketPort updateBasketPort;

    @Override
    public void handle(ClearBasketCommand command) {
        log.info("Clearing basket with id: {}", command.basketId());

        Basket basket = loadBasketPort.load(command.basketId());

        basket.clearAllItems();

        basket.recalculateTotal();

        updateBasketPort.update(basket);

        log.info("Basket cleared successfully: {}", command.basketId());
    }
}
