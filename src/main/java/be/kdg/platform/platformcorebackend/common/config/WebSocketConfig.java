package be.kdg.platform.platformcorebackend.common.config;

import be.kdg.platform.platformcorebackend.common.websocket.JwtStompChannelInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configures WebSocket messaging using STOMP for real-time communication
 * between the backend and connected clients.
 *
 * <p>
 * This configuration enables a simple in-memory message broker and defines
 * STOMP endpoints that clients can connect to. It also registers the
 * {@link JwtStompChannelInterceptor} to authenticate WebSocket connections.
 * </p>
 *
 * <p>
 * Connection details:
 * <ul>
 *     <li><strong>STOMP endpoint:</strong> <code>/ws</code> (with SockJS fallback)</li>
 *     <li><strong>Application destination prefix:</strong> <code>/app</code> (client → server)</li>
 *     <li><strong>Broker destination prefix:</strong> <code>/topic</code> (server → clients)</li>
 * </ul>
 * </p>
 *
 * <p>
 * Example client connection:
 * </p>
 * <pre>{@code
 * const socket = new SockJS('http://localhost:8080/ws');
 * const stompClient = Stomp.over(socket);
 * stompClient.connect(headers, () => {
 *   stompClient.subscribe('/topic/lobbies/123', callback);
 *   stompClient.send('/app/lobbies/123', {}, JSON.stringify(message));
 * });
 * }</pre>
 */
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    public static final String CLASS_NAME = WebSocketConfig.class.getName();

    private final JwtStompChannelInterceptor jwtStompChannelInterceptor;

    /**
     * Configures the message broker for handling STOMP messages.
     *
     * <p>
     * Enables a simple in-memory broker for broadcasting messages to
     * subscribed clients on destinations prefixed with <code>/topic</code>.
     * Sets the application destination prefix to <code>/app</code> for
     * client-to-server messages.
     * </p>
     *
     * @param registry the message broker registry to configure
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    /**
     * Registers STOMP endpoints for WebSocket connections.
     *
     * <p>
     * Clients can connect to <code>/ws</code> using either native WebSocket
     * or SockJS for fallback support in environments where WebSocket is not available.
     * </p>
     *
     * @param registry the STOMP endpoint registry
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*");
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
    }

    /**
     * Configures the inbound message channel to include JWT authentication.
     *
     * <p>
     * Registers the {@link JwtStompChannelInterceptor} to intercept
     * incoming messages and authenticate users based on JWT tokens
     * provided in the Authorization header.
     * </p>
     *
     * @param registration the channel registration configuration
     */
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(jwtStompChannelInterceptor);
    }
}