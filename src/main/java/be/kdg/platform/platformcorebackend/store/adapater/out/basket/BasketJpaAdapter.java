package be.kdg.platform.platformcorebackend.store.adapater.out.basket;

import be.kdg.platform.platformcorebackend.store.adapater.out.basketItem.BasketItemJpaEntity;
import be.kdg.platform.platformcorebackend.store.adapater.out.catalog.StoreCatalogJpaRepository;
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

/**
 * JPA adapter responsible for persisting and retrieving {@link Basket} aggregates.
 * Implements the ports for creating, loading, and updating basket data.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BasketJpaAdapter implements CreateBasketPort, LoadBasketPort, UpdateBasketPort {

    private static final String CLASS_NAME = BasketJpaAdapter.class.getSimpleName();

    /// Repositories
    private final BasketJpaRepository basketJpaRepository;

    /**
     * Loads a basket from persistence and converts it into the domain model.
     *
     * @param id the identifier of the basket
     * @return the corresponding {@link Basket}
     * @throws BasketNotFoundException if no such basket exists
     */
    @Override
    @Transactional
    public Basket load(BasketId id) {
        log.info("[{}] Loading basket {}",CLASS_NAME, id);

        Basket basket = basketJpaRepository.findById(id.id())
                .map(entity -> {
                    log.debug("[{}] Converting BasketJpaEntity {} to domain model",CLASS_NAME, id);
                    return toDomain(entity);
                })
                .orElseThrow(() -> {
                    log.error("[{}] Basket {} not found",CLASS_NAME, id);
                    return new BasketNotFoundException(id);
                });

        log.debug("Loaded basket {} (items: {}, total: {})",
                id, basket.getItems().size(), basket.getTotalPrice());

        return basket;
    }

    /**
     * Updates an existing basket in persistence.
     *
     * @param basket the basket to save
     */
    @Override
    @Transactional
    public void update(Basket basket) {
        log.info("[{}] Updating basket {}",CLASS_NAME, basket.getId());

        BasketJpaEntity entity = basketJpaRepository.findById(basket.getId().id())
                .orElseThrow(() -> new BasketNotFoundException(basket.getId()));

        toJpa(entity, basket);
    }

    /**
     * Persists a newly created basket.
     *
     * @param basket the new basket to persist
     */
    @Override
    public void create(Basket basket) {
        log.info("[{}] Creating new basket {}",CLASS_NAME, basket.getId());

        BasketJpaEntity entity = new BasketJpaEntity();
        entity.setId(basket.getId().id());
        toJpa(entity, basket);
        basketJpaRepository.save(entity);

        log.info("[{}] Basket {} created successfully",CLASS_NAME, basket.getId());
    }

    /**
     * Converts a JPA basket entity into a domain {@link Basket}.
     */
    private Basket toDomain(BasketJpaEntity entity) {
        Basket basket = new Basket(new BasketId(entity.getId()));
        entity.getItems().forEach(i -> {
            BasketItem item = new BasketItem(
                    new GameId(i.getGameId()),
                    i.getName(),
                    i.getPrice(),
                    i.getIconUrl()
            );
            basket.addItem(item);
        });
        basket.recalculateTotal();
        return basket;
    }

    /**
     * Converts a domain {@link Basket} into a {@link BasketJpaEntity}.
     */
    private void toJpa(BasketJpaEntity entity, Basket basket) {
        entity.setStatus(basket.getStatus());
        entity.setTotalPrice(basket.getTotalPrice().amount());

        entity.getItems().forEach(i -> i.setBasket(null));
        entity.getItems().clear();

        for (BasketItem item : basket.getItems()) {
            BasketItemJpaEntity itemEntity = new BasketItemJpaEntity();
            itemEntity.setGameId(item.getGameId().id());
            itemEntity.setName(item.getName());
            itemEntity.setPrice(item.getPrice());
            itemEntity.setIconUrl(item.getIconUrl());
            itemEntity.setBasket(entity);

            entity.getItems().add(itemEntity);
        }
    }
}

