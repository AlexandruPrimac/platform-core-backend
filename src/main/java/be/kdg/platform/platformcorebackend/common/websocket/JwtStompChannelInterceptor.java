package be.kdg.platform.platformcorebackend.common.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Component;

import java.security.Principal;

/**
 * Intercepts WebSocket STOMP messages to authenticate users via JWT tokens.
 *
 * <p>
 * This interceptor extracts JWT tokens from the Authorization header of
 * incoming STOMP messages, validates them, and attaches the authenticated
 * user's principal to the message context. This allows controllers to
 * access authenticated user information via the {@link Principal} parameter.
 * </p>
 *
 * <p>
 * Authentication is performed for:
 * <ul>
 *     <li>CONNECT - Initial WebSocket connection establishment</li>
 *     <li>SEND - When clients send messages to application destinations</li>
 * </ul>
 * </p>
 *
 * <p>
 * Expected header format: {@code Authorization: Bearer <jwt-token>}
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtStompChannelInterceptor implements ChannelInterceptor {

    private static final String CLASS_NAME = JwtStompChannelInterceptor.class.getSimpleName();

    private final JwtDecoder jwtDecoder;

    /**
     * Intercepts messages before they are sent to the channel.
     *
     * <p>
     * For CONNECT and SEND commands, this method extracts the JWT token
     * from the Authorization header, decodes it, and attaches a
     * {@link StompPrincipal} containing the user's subject (player ID)
     * to the message accessor.
     * </p>
     *
     * @param message the message being sent
     * @param channel the channel to which the message is being sent
     * @return the message with authenticated principal attached, or the original message if authentication fails
     */
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        // Authenticate on CONNECT (initial connection) and SEND (when publishing messages)
        if (StompCommand.CONNECT.equals(accessor.getCommand()) ||
                StompCommand.SEND.equals(accessor.getCommand())) {

            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                try {
                    Jwt jwt = jwtDecoder.decode(token);

                    accessor.setUser(new StompPrincipal(jwt.getSubject()));

                    log.debug("[{}] Authenticated WebSocket user {} for command {}",
                            CLASS_NAME, jwt.getSubject(), accessor.getCommand());

                    return MessageBuilder.createMessage(message.getPayload(), accessor.getMessageHeaders());
                } catch (Exception ex) {
                    log.warn("[{}] Failed to decode JWT for command {}: {}",
                            CLASS_NAME, accessor.getCommand(), ex.getMessage());
                }
            } else {
                log.warn("[{}] Missing or invalid Authorization header for STOMP command: {}",
                        CLASS_NAME, accessor.getCommand());
            }
        }

        return message;
    }

    /**
     * Simple implementation of {@link Principal} for STOMP authentication.
     *
     * <p>
     * Contains the authenticated user's unique identifier (typically player ID
     * extracted from the JWT subject claim).
     * </p>
     *
     * @param name the unique identifier of the authenticated user
     */
    public record StompPrincipal(String name) implements Principal {
        @Override
        public String getName() {
            return name;
        }
    }
}