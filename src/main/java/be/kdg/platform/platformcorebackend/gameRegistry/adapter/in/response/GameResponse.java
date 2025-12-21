package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.response;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.aggregate.Game;

import java.math.BigDecimal;

/**
 * Response DTO representing a game in the Game Registry.
 */
public record GameResponse(
        String id,
        String name,
        String description,
        String developerId,
        String genre,
        BigDecimal price,
        String status,
        Boolean externalAcl,
        String hostUrl
) {

    public static GameResponse from(Game game) {
        return new GameResponse(
                game.getId().id().toString(),
                game.getName(),
                game.getDescription(),
                game.getDeveloperId().id().toString(),
                game.getGenre(),
                game.getPrice(),
                game.getStatus().name(),
                game.getExternalAcl(),
                game.getHostUrl()
        );
    }
}