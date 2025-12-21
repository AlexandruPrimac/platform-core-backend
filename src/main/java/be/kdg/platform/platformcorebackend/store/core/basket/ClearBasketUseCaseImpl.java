package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.port.in.basket.clear.ClearBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.basket.clear.ClearBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation for clearing all items from a basket.
 * Loads an existing basket, clears its contents, recalculates totals,
 * and persists the updated state.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClearBasketUseCaseImpl implements ClearBasketUseCase {

    private static final String CLASS_NAME = ClearBasketUseCaseImpl.class.getSimpleName();

    /// Ports
    private final LoadBasketPort loadBasketPort;
    private final UpdateBasketPort updateBasketPort;

    /**
     * Clears all items from the specified basket.
     *
     * @param command contains the basket identifier to clear
     */
    @Override
    public void handle(ClearBasketCommand command) {
        log.info("[{}] Starting clear operation for basket {}", CLASS_NAME, command.basketId());

        Basket basket = loadBasketPort.load(command.basketId());
        log.debug("[{}] Loaded basket {} with {} items before clearing",
                CLASS_NAME, command.basketId(), basket.getItems().size());

        basket.clearAllItems();
        log.debug("[{}] Basket {} items cleared", CLASS_NAME, command.basketId());

        basket.recalculateTotal();
        log.debug("[{}] Basket {} total price recalculated to {}",
                CLASS_NAME, command.basketId(), basket.getTotalPrice());

        updateBasketPort.update(basket);
        log.info("[{}] Basket {} cleared and updated successfully", CLASS_NAME, command.basketId());
    }
}

