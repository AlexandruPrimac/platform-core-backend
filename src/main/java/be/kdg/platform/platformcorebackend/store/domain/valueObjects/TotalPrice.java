package be.kdg.platform.platformcorebackend.store.domain.valueObjects;

import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;

import java.math.BigDecimal;
import java.util.List;

/**
 * Represents the aggregated total price of all items in a basket.
 *
 * @param amount computed monetary total
 */
public record TotalPrice(BigDecimal amount) {

    public static TotalPrice fromItems(List<BasketItem> items) {
        return new TotalPrice(
                items.stream()
                        .map(BasketItem::getPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
    }
}

