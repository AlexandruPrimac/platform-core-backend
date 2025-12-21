package be.kdg.platform.platformcorebackend.store.port.in.basket.clear;

/**
 * Use case for clearing all items from a basket.
 */
public interface ClearBasketUseCase {
    void handle(ClearBasketCommand command);
}
