package be.kdg.platform.platformcorebackend.store.core.basket;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import be.kdg.platform.platformcorebackend.store.port.in.basket.AddToBasketCommand;
import be.kdg.platform.platformcorebackend.store.port.in.basket.AddToBasketUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.catalog.LoadStoreCatalogPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddToBasketUseCaseImpl implements AddToBasketUseCase {

    private static final String CLASS_NAME = AddToBasketUseCaseImpl.class.getSimpleName();

    private final LoadBasketPort loadBasketPort;
    private final UpdateBasketPort updateBasketPort;
    private final LoadStoreCatalogPort loadStoreCatalogPort;

    @Override
    public void handle(AddToBasketCommand command) {
        // 1️⃣ Load basket
        Basket basket = loadBasketPort.load(command.basketId());

        // 2️⃣ Lookup game in catalog
        Optional<StoreCatalogEntry> game = loadStoreCatalogPort.findById(command.gameId());

        // 3️⃣ Create basket item using catalog data
        BasketItem item = new BasketItem(game.get().id(), game.get().name(), game.get().price());

        // 4️⃣ Add item to basket
        basket.addItem(item);

        // 5️⃣ Save basket
        updateBasketPort.update(basket);
    }


}
