package be.kdg.platform.platformcorebackend.store.core.payment;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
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

    /// Initializes the Stripe API with the provided secret key. (I store it in .env locally and I added paulschwarz:spring-dotenv dependency, to reference it here)
    public StripeService(@Value("${STRIPE_API_KEY}") String apiKey) {
        Stripe.apiKey = apiKey;
    }

    /**
     * Creates a new Stripe checkout session for an order.
     *
     * @param basketId    the ID of the order to be paid
     * @param totalPrice the total price of the order
     * @param email      the customer's email address
     * @return a URL that redirects the customer to Stripe's hosted checkout page
     * @throws RuntimeException if session creation fails
     */
    public String createCheckoutSession(String basketId, BigDecimal totalPrice, String email) {
        try {
            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl("http://localhost:5173/success?orderId=" + basketId + "&session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl("http://localhost:5173/cancel")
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
}
