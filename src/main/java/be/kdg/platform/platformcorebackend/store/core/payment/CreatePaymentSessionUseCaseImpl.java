package be.kdg.platform.platformcorebackend.store.core.payment;

import be.kdg.platform.platformcorebackend.common.events.SpringDomainEventPublisher;
import be.kdg.platform.platformcorebackend.common.events.store.PlayerGameBoughtEvent;
import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.enums.BasketStatus;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.port.in.payment.CreatePaymentSessionUseCase;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Use case implementation for creating a Stripe payment session for the basket.
 * <p>
 * Fetches basket details and initiates a checkout session with Stripe.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreatePaymentSessionUseCaseImpl implements CreatePaymentSessionUseCase {

    private static final String CLASS_NAME = CreatePaymentSessionUseCaseImpl.class.getSimpleName();

    private final LoadBasketPort loadBasketPort;
    private final StripeService stripeService;
    private final SpringDomainEventPublisher eventPublisher;

    @Override
    @Transactional
    public String createPaymentSession(String basketId, String playerId) {
        log.info("[{}] Creating payment session for basket: {} by player: {}", CLASS_NAME, basketId, playerId);

        // Load basket using BasketId instead of GameId
        Basket basket = loadBasketPort.load(BasketId.from(basketId));

        // Validate basket
        if (basket.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot create payment session for empty basket");
        }

        if (basket.getStatus() != BasketStatus.OPEN) {
            throw new IllegalStateException("Basket is not open for checkout");
        }

        // Create checkout session with playerId metadata
        String checkoutUrl = stripeService.createCheckoutSession(
                basket.getId().id().toString(),
                playerId,
                basket.getTotalPrice().amount(),
                basket.getItems().toString()
        );

        // Publish PlayerGameBoughtEvent
        List<UUID> gameIds = basket.getItems().stream()
                .map(item -> item.getGameId().id())
                .toList();

        PlayerGameBoughtEvent event = PlayerGameBoughtEvent.of(UUID.fromString(playerId), gameIds);
        eventPublisher.publish(event);

        log.info("[{}] Published PlayerGameBoughtEvent for player {} with {} games", CLASS_NAME, playerId, gameIds.size());
        log.info("[{}] Payment session created for basket: {} by player: {}", CLASS_NAME, basketId, playerId);
        return checkoutUrl;
    }
}

