package be.kdg.platform.platformcorebackend.store.adapater.in.controllers;

import be.kdg.platform.platformcorebackend.store.port.in.payment.CreatePaymentSessionUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controller responsible for handling payment-related operations.
 * <p>
 * This controller exposes endpoints to initiate payment sessions
 * for specific orders. It delegates the business logic to the
 * {@link CreatePaymentSessionUseCase}, which interacts with the
 * payment provider (e.g., Stripe) to create secure checkout sessions.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    /// Use case responsible for creating payment sessions
    private final CreatePaymentSessionUseCase createPaymentSessionUseCase;


    public PaymentController(CreatePaymentSessionUseCase createPaymentSessionUseCase) {
        this.createPaymentSessionUseCase = createPaymentSessionUseCase;
    }

    /**
     * Creates a new payment session for the given order.
     * <p>
     * This endpoint is typically called by the frontend after a user
     * proceeds to checkout. It returns a URL for the payment provider's
     * checkout page.
     */
    @PostMapping("/{basketId}/session")
    @PreAuthorize("hasAuthority('player')")
    public ResponseEntity<?> createPaymentSession(
            @PathVariable String basketId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            /// Extract player ID from JWT token
            String playerId = jwt.getSubject();

            /// Create a payment session for the provided order ID
            String checkoutUrl = createPaymentSessionUseCase.createPaymentSession(basketId, playerId);

            /// Return the payment URL in a JSON response
            return ResponseEntity.ok(Map.of("url", checkoutUrl));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
