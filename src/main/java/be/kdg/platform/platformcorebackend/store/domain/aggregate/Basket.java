package be.kdg.platform.platformcorebackend.store.domain.aggregate;

import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.TotalPrice;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class Basket {

    private final BasketId id;
    private final List<BasketItem> items = new ArrayList<>();
    private TotalPrice totalPrice;

    public Basket(BasketId id) {
        this.id = id;
    }


}
