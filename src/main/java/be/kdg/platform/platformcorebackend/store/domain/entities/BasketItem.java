package be.kdg.platform.platformcorebackend.store.domain.entities;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * Represents a single purchasable game item inside a basket.
 * Holds game identity, display name, and unit price.
 */
@Getter
public class BasketItem {

    private final GameId gameId;
    private final String name;
    private final BigDecimal price;

    /**
     * Creates a new basket item instance.
     *
     * @param gameId the unique game identifier
     * @param name the display name of the game
     * @param price the unit price of the game
     */
    public BasketItem(GameId gameId, String name, BigDecimal price) {
        this.gameId = gameId;
        this.name = name;
        this.price = price;
    }

    /**
     * Factory method for creating a basket item.
     *
     * @param gameId the game identifier
     * @param name the display name
     * @param price the unit price
     * @return a new {@link BasketItem} instance
     */
    public static BasketItem create(GameId gameId, String name, BigDecimal price) {
        return new BasketItem(gameId, name, price);
    }
}
