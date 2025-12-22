package be.kdg.platform.platformcorebackend.store.adapater.in.request;

/**
 * Request DTO for removing a game from a basket.
 */
public record RemoveFromBasketRequest(
        String gameId
) {
}
