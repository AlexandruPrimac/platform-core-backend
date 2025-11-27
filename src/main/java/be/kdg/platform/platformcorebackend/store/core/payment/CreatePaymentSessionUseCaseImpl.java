package be.kdg.platform.platformcorebackend.store.core.payment;

import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.enums.BasketStatus;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.port.in.payment.CreatePaymentSessionUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case implementation for creating a Stripe payment session for the basket.
 * <p>
 * Fetches basket details and initiates a checkout session with Stripe.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreatePaymentSessionUseCaseImpl implements CreatePaymentSessionUseCase {

    private final LoadBasketPort loadBasketPort;
    private final StripeService stripeService;

    @Override
    @Transactional
    public String createPaymentSession(String basketId) {
        log.info("Creating payment session for basket: {}", basketId);

        // Load basket using BasketId instead of GameId
        Basket basket = loadBasketPort.load(BasketId.from(basketId));

        // Validate basket
        if (basket.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot create payment session for empty basket");
        }

        if (basket.getStatus() != BasketStatus.OPEN) {
            throw new IllegalStateException("Basket is not open for checkout");
        }

        // Create checkout session
        String checkoutUrl = stripeService.createCheckoutSession(
                basket.getId().id().toString(),
                basket.getTotalPrice().amount(),
                basket.getItems().toString()
        );

        log.info("Payment session created for basket: {}", basketId);
        return checkoutUrl;
    }
}

