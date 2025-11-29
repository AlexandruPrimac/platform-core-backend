package be.kdg.platform.platformcorebackend.store.domain.aggregate;

import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;
import be.kdg.platform.platformcorebackend.store.domain.enums.BasketStatus;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.TotalPrice;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a user's shopping basket containing selected games.
 * Tracks basket items, total price, and lifecycle status.
 */
@Getter
public class Basket {

    /// Unique identifier of the basket.
    private final BasketId id;

    /// Mutable list of items currently in the basket
    private final List<BasketItem> items = new ArrayList<>();

    /// Current status of the basket lifecycle.
    private BasketStatus status = BasketStatus.OPEN;

    /// Total price derived from all items in the basket.
    private TotalPrice totalPrice = TotalPrice.fromItems(items);

    public Basket(BasketId id) {
        this.id = Objects.requireNonNull(id);
    }


    /**
     * Add a new item to the basket
     */
    public void addItem(BasketItem item) {
        checkBasketOpen();
        if (items.stream().anyMatch(i -> i.getGameId().equals(item.getGameId()))) {
            throw new IllegalArgumentException("Game already in basket: " + item.getName());
        }
        items.add(item);
        recalculateTotal();
    }

    /**
     * Remove an item from the basket by gameId
     */
    public void removeItem(GameId gameId) {
        checkBasketOpen();
        boolean removed = items.removeIf(i -> i.getGameId().equals(gameId));
        if (!removed) {
            throw new IllegalArgumentException("Game not found in basket: " + gameId);
        }
        recalculateTotal();
    }

    /**
     * Clear basket
     */
    public void clearAllItems() {
        checkBasketOpen();
        items.clear();
        recalculateTotal();
    }

    /**
     * Recalculate total price based on current items
     */
    public void recalculateTotal() {
        this.totalPrice = TotalPrice.fromItems(items);
    }

    /**
     * Mark the basket as checked out
     */
    public void checkout() {
        checkBasketOpen();
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot checkout empty basket");
        }
        this.status = BasketStatus.CHECKED_OUT;
    }

    private void checkBasketOpen() {
        if (status != BasketStatus.OPEN) {
            throw new IllegalStateException("Basket is not open");
        }
    }

    public List<BasketItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
