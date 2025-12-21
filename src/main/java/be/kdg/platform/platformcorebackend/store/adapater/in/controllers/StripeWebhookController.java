package be.kdg.platform.platformcorebackend.store.adapater.in.controllers;

import be.kdg.platform.platformcorebackend.common.events.SpringDomainEventPublisher;
import be.kdg.platform.platformcorebackend.common.events.store.PlayerGameBoughtEvent;
import be.kdg.platform.platformcorebackend.store.core.payment.StripeService;
import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.ids.BasketId;
import be.kdg.platform.platformcorebackend.store.port.out.basket.LoadBasketPort;
import be.kdg.platform.platformcorebackend.store.port.out.basket.UpdateBasketPort;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Controller for handling Stripe webhook events.
 * Processes payment confirmations and publishes domain events.
 */
@Slf4j
@RestController
@RequestMapping("/api/webhooks/stripe")
@RequiredArgsConstructor
public class StripeWebhookController {

    private static final String CLASS_NAME = StripeWebhookController.class.getSimpleName();

    private final StripeService stripeService;
    private final SpringDomainEventPublisher eventPublisher;
    private final LoadBasketPort loadBasketPort;
    private final UpdateBasketPort updateBasketPort;

    /**
     * Handles Stripe webhook events.
     * Verifies the signature and processes checkout.session.completed events.
     *
     * @param payload the raw request body from Stripe
     * @param sigHeader the Stripe-Signature header
     * @return 200 OK if processed successfully, 400 if signature verification fails
     */
    @PostMapping
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {

        log.info("[{}] Received Stripe webhook", CLASS_NAME);

        Event event;
        try {
            event = stripeService.constructEvent(payload, sigHeader);
        } catch (SignatureVerificationException e) {
            log.error("[{}] Invalid signature on Stripe webhook", CLASS_NAME, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        } catch (Exception e) {
            log.error("[{}] Error processing Stripe webhook", CLASS_NAME, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Webhook processing failed");
        }

        log.debug("[{}] Stripe event type: {}", CLASS_NAME, event.getType());

        // Handle the checkout.session.completed event
        if ("checkout.session.completed".equals(event.getType())) {
            handleCheckoutSessionCompleted(event);
        } else {
            log.debug("[{}] Unhandled event type: {}", CLASS_NAME, event.getType());
        }

        return ResponseEntity.ok("Webhook received");
    }

    /**
     * Processes a successful checkout session completion.
     * Extracts metadata, loads basket, publishes event, and updates basket status.
     *
     * @param event the Stripe Event containing the Session data
     */
    private void handleCheckoutSessionCompleted(Event event) {
        try {
            Session session = (Session) event.getDataObjectDeserializer()
                    .getObject()
                    .orElseThrow(() -> new IllegalStateException("Could not deserialize session"));

            Map<String, String> metadata = session.getMetadata();
            String basketIdString = metadata.get("basketId");
            String playerIdString = metadata.get("playerId");

            if (basketIdString == null || playerIdString == null) {
                log.error("[{}] Missing basketId or playerId in session metadata. Session ID: {}", CLASS_NAME, session.getId());
                return;
            }

            log.info("[{}] Processing successful payment for basket {} by player {}", CLASS_NAME, basketIdString, playerIdString);

            // Load basket to get game IDs
            BasketId basketId = BasketId.from(basketIdString);
            Basket basket = loadBasketPort.load(basketId);

            // Extract game IDs from basket
            List<UUID> gameIds = basket.getItems().stream()
                    .map(item -> item.getGameId().id())
                    .toList();

            if (gameIds.isEmpty()) {
                log.warn("[{}] Basket {} has no items. Skipping event publication.", CLASS_NAME, basketIdString);
                return;
            }

            // Publish the domain event
            UUID playerId = UUID.fromString(playerIdString);
            PlayerGameBoughtEvent gameBoughtEvent = PlayerGameBoughtEvent.of(playerId, gameIds);
            eventPublisher.publish(gameBoughtEvent);

            log.info("[{}] Published PlayerGameBoughtEvent for player {} with {} games", CLASS_NAME, playerId, gameIds.size());

            // Update basket status to CHECKED_OUT
            basket.checkout();
            updateBasketPort.update(basket);

            log.info("[{}] Basket {} marked as checked out", CLASS_NAME, basketIdString);

        } catch (Exception e) {
            log.error("[{}] Error handling checkout.session.completed event", CLASS_NAME, e);
        }
    }
}
