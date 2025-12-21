package be.kdg.platform.platformcorebackend.store.adapater.in.events;

import be.kdg.platform.platformcorebackend.common.events.gameRegistry.GameApprovedStoreEvent;
import be.kdg.platform.platformcorebackend.common.events.gameRegistry.GameDisabledStoreEvent;
import be.kdg.platform.platformcorebackend.store.adapater.out.catalog.StoreCatalogJpaEntity;
import be.kdg.platform.platformcorebackend.store.adapater.out.catalog.StoreCatalogJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Event listener for game registry events affecting the store catalog.
 * Handles game approval and disablement events by synchronizing the store catalog.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StoreCatalogListener {

    private static final String CLASS_NAME = StoreCatalogListener.class.getSimpleName();

    private final StoreCatalogJpaRepository catalogRepository;

    @EventListener
    public void onGameApproved(GameApprovedStoreEvent event) {
        log.info("[{}] Store Module received new game: {}", CLASS_NAME, event.name());

        // Map Event -> Store Catalog Entity
        StoreCatalogJpaEntity entity = new StoreCatalogJpaEntity();
        entity.setGameId(event.gameId());
        entity.setDeveloperId(event.developerId());
        entity.setName(event.name());
        entity.setDescription(event.description());
        entity.setRules(event.rules());
        entity.setGenre(event.genre());
        entity.setPrice(event.price());
        entity.setIconUrl(event.iconUrl());
        entity.setActive(true);

        // Save to Store DB
        catalogRepository.save(entity);
        log.info("[{}] Game '{}' successfully added to Store Catalog.", CLASS_NAME, event.name());
    }

    @EventListener
    public void onGameDisabled(GameDisabledStoreEvent event) {

        StoreCatalogJpaEntity entity = catalogRepository.findById(event.gameId())
                .orElseThrow(() ->
                        new IllegalStateException("Game not found in store catalog")
                );

        entity.setActive(false);
        catalogRepository.save(entity);

        log.info("[{}] Game {} disabled in Store Catalog", CLASS_NAME, event.gameId());
    }
}