package be.kdg.platform.platformcorebackend.store.port.in.basket.add;

/**
 * Use case for adding a game to a basket.
 */
public interface AddToBasketUseCase {
    void handle(AddToBasketCommand command);
}
