package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.port.in.basket.add.AddToBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.basket.add.AddToBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.catalog.LoadStoreCatalogPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Use case implementation for adding a game to a user's basket.
 * Loads the basket, validates the catalog entry, creates the basket item,
 * and persists the updated basket.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AddToBasketUseCaseImpl implements AddToBasketUseCase {

    private static final String CLASS_NAME = AddToBasketUseCaseImpl.class.getSimpleName();

    /// Ports
    private final LoadBasketPort loadBasketPort;
    private final UpdateBasketPort updateBasketPort;
    private final LoadStoreCatalogPort loadStoreCatalogPort;

    /**
     * Adds a game to a basket using catalog data.
     *
     * @param command contains basket and game identifiers
     */
    @Override
    public void handle(AddToBasketCommand command) {
        log.info("[{}] Starting add-to-basket operation: basket={}, game={}",
                CLASS_NAME, command.basketId(), command.gameId());

        /// Load basket
        Basket basket = loadBasketPort.load(command.basketId());
        log.debug("[{}] Loaded basket {} containing {} items",
                CLASS_NAME, command.basketId(), basket.getItems().size());

        /// Lookup game in catalog
        Optional<StoreCatalogEntry> gameOpt = loadStoreCatalogPort.findById(command.gameId());
        if (gameOpt.isEmpty()) {
            log.error("[{}] Game {} not found in catalog", CLASS_NAME, command.gameId());
            throw new IllegalArgumentException("Game not found in catalog: " + command.gameId());
        }

        StoreCatalogEntry game = gameOpt.get();
        log.debug("[{}] Found catalog entry for game {} (name={}, price={})",
                CLASS_NAME, command.gameId(), game.name(), game.price());

        /// Create basket item using catalog data
        BasketItem item = new BasketItem(game.id(), game.name(), game.price(), game.iconUrl());

        /// Add item to basket
        basket.addItem(item);
        log.debug("[{}] Item '{}' added to basket {}. New total items: {}",
                CLASS_NAME, game.name(), command.basketId(), basket.getItems().size());

        /// Save basket
        updateBasketPort.update(basket);
        log.info("[{}] Basket {} updated successfully after adding game {}",
                CLASS_NAME, command.basketId(), command.gameId());
    }
}
