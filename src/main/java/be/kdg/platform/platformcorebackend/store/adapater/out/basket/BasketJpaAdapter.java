package be.kdg.platform.platformcorebackend.store.adapater.out.basket;

import be.kdg.platform.platformcorebackend.store.adapater.out.basketItem.BasketItemJpaEntity;
import be.kdg.platform.platformcorebackend.store.adapater.out.catalog.StoreCatalogJpaEntity;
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

    /// Repositories
    private final BasketJpaRepository basketJpaRepository;
    private final StoreCatalogJpaRepository catalogRepository;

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
        log.info("Loading basket {}", id);

        Basket basket = basketJpaRepository.findById(id.id())
                .map(entity -> {
                    log.debug("Converting BasketJpaEntity {} to domain model", id);
                    return toDomain(entity);
                })
                .orElseThrow(() -> {
                    log.error("Basket {} not found", id);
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
        log.info("Updating basket {}", basket.getId());

        BasketJpaEntity entity = toJpa(basket);
        log.debug("Converted domain basket {} to JPA entity, saving...", basket.getId());

        basketJpaRepository.save(entity);

        log.info("Basket {} updated successfully", basket.getId());
    }

    /**
     * Persists a newly created basket.
     *
     * @param basket the new basket to persist
     */
    @Override
    public void create(Basket basket) {
        log.info("Creating new basket {}", basket.getId());

        BasketJpaEntity entity = toJpa(basket);
        basketJpaRepository.save(entity);

        log.info("Basket {} created successfully", basket.getId());
    }

    /**
     * Converts a JPA basket entity into a domain {@link Basket}.
     */
    private Basket toDomain(BasketJpaEntity entity) {
        Basket basket = new Basket(new BasketId(entity.getId()));
        entity.getItems().forEach(i -> {
            BasketItem item = new BasketItem(
                    new GameId(i.getGame().getGameId()),
                    i.getName(),
                    i.getPrice()
            );
            basket.addItem(item);
        });
        basket.recalculateTotal();
        return basket;
    }

    /**
     * Converts a domain {@link Basket} into a {@link BasketJpaEntity}.
     * Also resolves catalog references for each item.
     */
    private BasketJpaEntity toJpa(Basket basket) {
        BasketJpaEntity entity = new BasketJpaEntity();
        entity.setId(basket.getId().id());
        entity.setStatus(basket.getStatus());
        entity.setTotalPrice(basket.getTotalPrice().amount());

        basket.getItems().forEach(item -> {
            StoreCatalogJpaEntity gameEntity = catalogRepository.findById(item.getGameId().id())
                    .orElseThrow(() -> {
                        log.error("Catalog entry missing for game {}", item.getGameId());
                        return new RuntimeException("Game not found: " + item.getGameId());
                    });

            entity.getItems().add(new BasketItemJpaEntity(item, gameEntity, entity));
        });

        return entity;
    }
}

