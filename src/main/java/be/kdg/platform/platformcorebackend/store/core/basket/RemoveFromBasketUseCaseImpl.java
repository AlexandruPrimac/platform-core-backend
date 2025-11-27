package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.port.in.basket.remove.RemoveFromBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.basket.remove.RemoveFromBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Use case implementation for removing a game from a basket.
 * Loads the basket, removes the specified item, recalculates totals,
 * and persists the updated basket state.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RemoveFromBasketUseCaseImpl implements RemoveFromBasketUseCase {

    /// Ports
    private final LoadBasketPort loadBasketPort;
    private final UpdateBasketPort updateBasketPort;

    /**
     * Removes a game from a basket and updates its total price.
     *
     * @param command contains basket and game identifiers
     */
    @Override
    public void handle(RemoveFromBasketCommand command) {
        log.info("Starting remove-from-basket operation: basket={}, game={}",
                command.basketId(), command.gameId());

        /// Load basket
        Basket basket = loadBasketPort.load(command.basketId());
        log.debug("Loaded basket {} with {} items before removal",
                command.basketId(), basket.getItems().size());

        /// Remove item
        basket.removeItem(command.gameId());
        log.debug("Removed game {} from basket {}", command.gameId(), command.basketId());

        /// Recalculate total price
        basket.recalculateTotal();
        log.debug("Recalculated total price for basket {}: {}",
                command.basketId(), basket.getTotalPrice());

        /// Persist updated basket
        updateBasketPort.update(basket);
        log.info("Basket {} updated successfully after removing game {}",
                command.basketId(), command.gameId());
    }
}

