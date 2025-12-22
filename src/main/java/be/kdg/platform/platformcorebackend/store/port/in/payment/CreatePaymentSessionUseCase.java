package be.kdg.platform.platformcorebackend.store.port.in.payment;
/**
 * Use case interface for create payment session use operations
 */
public interface CreatePaymentSessionUseCase {
    String createPaymentSession(String basketId, String playerId);
}
