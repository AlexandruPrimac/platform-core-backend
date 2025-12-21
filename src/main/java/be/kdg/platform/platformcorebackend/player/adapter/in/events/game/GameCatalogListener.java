package be.kdg.platform.platformcorebackend.player.adapter.in.events.game;

import be.kdg.platform.platformcorebackend.common.events.gameRegistry.GameApprovedPlayerEvent;
import be.kdg.platform.platformcorebackend.player.adapter.out.catalog.GameCatalogJpaEntity;
import be.kdg.platform.platformcorebackend.player.adapter.out.catalog.GameCatalogJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Event listener for game catalog synchronization in the player bounded context.
 * <p>
 * Maintains a projection of approved games from the game registry
 * for use in player game libraries, wishlists, and session creation.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GameCatalogListener {

    private static final String CLASS_NAME = GameCatalogListener.class.getSimpleName();

    /// Repositories
    private final GameCatalogJpaRepository catalogRepository;

    @EventListener
    public void onGameApproved(GameApprovedPlayerEvent event) {
        log.info("[{}] Player game catalog received new game: {}", CLASS_NAME, event.name());

        // Map Event -> Player Catalog Entity
        GameCatalogJpaEntity entity = new GameCatalogJpaEntity();
        entity.setGameId(event.gameId());
        entity.setName(event.name());
        entity.setDescription(event.description());
        entity.setIconUrl(event.iconUrl());
        entity.setPrice(event.price());
        entity.setGenre(event.genre());
        entity.setInboundChannel(event.inboundChannel());
        entity.setOutboundChannel(event.outboundChannel());
        entity.setExternalAcl(event.externalAcl());
        if (entity.getExternalAcl() == Boolean.TRUE){
            entity.setHostUrl("http://localhost:3333");
        }
        entity.setHostUrl("http://localhost:9001/play");

        // Save to Store DB
        catalogRepository.save(entity);
        log.info("[{}] Game '{}' successfully added to Player Game Catalog.", CLASS_NAME, event.name());
    }
}
