package be.kdg.platform.platformcorebackend.store.adapater.out.basket;

import be.kdg.platform.platformcorebackend.store.adapater.out.basketItem.BasketItemJpaEntity;
import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;
import be.kdg.platform.platformcorebackend.store.domain.exceptions.BasketNotFoundException;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.GameId;
import be.kdg.platform.platformcorebackend.store.port.out.basket.CreateBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BasketJpaAdapter implements CreateBasketPort, LoadBasketPort, UpdateBasketPort {

    private final BasketJpaRepository basketJpaRepository;


    @Override
    @Transactional
    public Basket load(BasketId id) {
        return basketJpaRepository.findById(id.id())
                .map(this::toDomain)
                .orElseThrow(() -> new BasketNotFoundException(id));
    }

    @Override
    @Transactional
    public void update(Basket basket) {
        basketJpaRepository.save(toJpa(basket));
    }

    @Override
    public void create(Basket basket) {
        basketJpaRepository.save(toJpa(basket));
    }

    // Convert JPA entity -> domain aggregate
    private Basket toDomain(BasketJpaEntity entity) {
        Basket basket = new Basket(new BasketId(entity.getId()));
        entity.getItems().forEach(i ->
                basket.addItem(new BasketItem(GameId.from(String.valueOf(i.getGame())), i.getName(), i.getPrice()))
        );
        return basket;
    }


    // Convert domain aggregate -> JPA entity
    private BasketJpaEntity toJpa(Basket basket) {
        BasketJpaEntity entity = new BasketJpaEntity();
        entity.setId(basket.getId().id());
        entity.setStatus(basket.getStatus());
        entity.setTotalPrice(basket.getTotalPrice().amount());
        basket.getItems().forEach(i ->
                entity.getItems().add(new BasketItemJpaEntity(i, entity))
        );
        return entity;
    }
}
