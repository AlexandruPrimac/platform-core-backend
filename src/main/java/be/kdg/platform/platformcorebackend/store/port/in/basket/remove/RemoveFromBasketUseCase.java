package be.kdg.platform.platformcorebackend.store.port.in.basket.remove;
/**
 * Use case interface for remove from basket use operations.
 */
public interface RemoveFromBasketUseCase {
    void handle(RemoveFromBasketCommand command);
}
