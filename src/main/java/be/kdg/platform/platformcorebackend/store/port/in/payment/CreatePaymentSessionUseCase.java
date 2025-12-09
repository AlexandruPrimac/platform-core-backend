package be.kdg.platform.platformcorebackend.store.port.in.payment;

public interface CreatePaymentSessionUseCase {
    String createPaymentSession(String basketId, String playerId);
}
