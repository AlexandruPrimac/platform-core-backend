package be.kdg.platform.platformcorebackend.store.core.payment;

import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Service responsible for integrating with Stripe's payment API.
 * <p>
 * Handles the creation of checkout sessions for customer payments.
 */
@Service
public class StripeService {

    private final String webhookSecret;
    private final String successUrl;
    private final String cancelUrl;

    /// Initializes the Stripe API with the provided secret key. (I store it in .env locally and I added paulschwarz:spring-dotenv dependency, to reference it here)
    public StripeService(
            @Value("${STRIPE_API_KEY}") String apiKey,
            @Value("${STRIPE_WEBHOOK_SECRET:}") String webhookSecret,
            @Value("${stripe.success-url}") String successUrl,
            @Value("${stripe.cancel-url}") String cancelUrl) {
        Stripe.apiKey = apiKey;
        this.webhookSecret = webhookSecret;
        this.successUrl = successUrl;
        this.cancelUrl = cancelUrl;
    }

    /**
     * Creates a new Stripe checkout session for an order.
     *
     * @param basketId    the ID of the order to be paid
     * @param playerId    the ID of the player making the purchase
     * @param totalPrice  the total price of the order
     * @param description description of the items being purchased
     * @return a URL that redirects the customer to Stripe's hosted checkout page
     * @throws RuntimeException if session creation fails
     */
    public String createCheckoutSession(String basketId, String playerId, BigDecimal totalPrice, String description) {
        try {
            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl(successUrl + "?orderId=" + basketId + "&session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl(cancelUrl)
                    // Add metadata to retrieve in webhook
                    .putMetadata("basketId", basketId)
                    .putMetadata("playerId", playerId)
                    .addLineItem(
                            SessionCreateParams.LineItem.builder()
                                    .setQuantity(1L)
                                    .setPriceData(
                                            SessionCreateParams.LineItem.PriceData.builder()
                                                    .setCurrency("eur")
                                                    .setUnitAmount(totalPrice.multiply(BigDecimal.valueOf(100)).longValueExact())
                                                    .setProductData(
                                                            SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                    .setName("Order " + basketId)
                                                                    .setDescription(description)
                                                                    .build()
                                                    )
                                                    .build()
                                    )
                                    .build()
                    )
                    .build();

            Session session = Session.create(params);
            return session.getUrl();
        } catch (StripeException e) {
            throw new RuntimeException("Failed to create Stripe session", e);
        }
    }

    /**
     * Verifies the Stripe webhook signature and constructs the event.
     *
     * @param payload   the raw payload from the webhook request
     * @param sigHeader the Stripe-Signature header value
     * @return the verified Event object
     * @throws SignatureVerificationException if signature verification fails
     */
    public Event constructEvent(String payload, String sigHeader) throws SignatureVerificationException {
        if (webhookSecret == null || webhookSecret.isEmpty()) {
            throw new IllegalStateException("Stripe webhook secret is not configured");
        }
        return Webhook.constructEvent(payload, sigHeader, webhookSecret);
    }
}
