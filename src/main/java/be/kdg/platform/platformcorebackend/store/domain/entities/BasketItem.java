package be.kdg.platform.platformcorebackend.store.domain.entities;

import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class BasketItem {

    private final GameId gameId;
    private final String name;
    private final BigDecimal price;

    public BasketItem(GameId gameId, String name, BigDecimal price) {
        this.gameId = gameId;
        this.name = name;
        this.price = price;
    }

    public static BasketItem create(GameId gameId, String name, BigDecimal price) {
        return new BasketItem(gameId, name, price);
    }
}
