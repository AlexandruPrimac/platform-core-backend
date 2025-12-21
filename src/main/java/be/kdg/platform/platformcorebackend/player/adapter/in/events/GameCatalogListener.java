package be.kdg.platform.platformcorebackend.player.adapter.in.events;

import be.kdg.platform.platformcorebackend.common.events.gameRegistry.GameApprovedPlayerEvent;
import be.kdg.platform.platformcorebackend.player.adapter.out.catalog.GameCatalogJpaEntity;
import be.kdg.platform.platformcorebackend.player.adapter.out.catalog.GameCatalogJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameCatalogListener {

    private final GameCatalogJpaRepository catalogRepository;

    @EventListener
    public void onGameApproved(GameApprovedPlayerEvent event) {
        log.info("Player game catalog received new game: {}", event.name());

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
        log.info("Game '{}' successfully added to Player Game Catalog.", event.name());
    }
}
