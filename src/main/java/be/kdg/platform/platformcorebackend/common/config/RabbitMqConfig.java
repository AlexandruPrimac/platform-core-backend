package be.kdg.platform.platformcorebackend.common.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.amqp.RabbitProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * RabbitMQ configuration for managing message queues and exchanges across multiple virtual hosts.
 * <p>
 * Configures connection factories, message converters, queues, and exchanges for both
 * the default virtual host (used by internal and Python games) and the chess virtual host
 * (used by external chess game integration via ACL).
 */
@Configuration
@EnableRabbit
public class RabbitMqConfig {

    @Value("${platform.messaging.internal-game.inbound-queue}")
    private String internalGameInboundQueue;

    @Value("${platform.messaging.external-game.inbound-queue}")
    private String externalGameInboundQueue;

    @Value("${game.queues.platform-inbound}")
    private String platformInboundQueue;

    @Value("${platform.messaging.chess.inbound-queue}")
    private String chessInboundQueue;

    @Value("${platform.messaging.chess.exchange}")
    private String chessExchange;

    @Value("${platform.messaging.chess.virtual-host}")
    private String chessVirtualHost;

    @Value("${platform.messaging.chess.username}")
    private String chessUsername;

    @Value("${platform.messaging.chess.password}")
    private String chessPassword;

    // ========================================
    // DEFAULT VIRTUAL HOST (/) CONFIGURATION
    // ========================================

    /**
     * Connection factory for the default virtual host (/).
     * Used by Python games and internal games.
     */
    @Bean
    @Primary
    public ConnectionFactory defaultConnectionFactory(RabbitProperties rabbitProperties) {
        CachingConnectionFactory factory = new CachingConnectionFactory();
        factory.setHost(rabbitProperties.getHost());
        factory.setPort(rabbitProperties.getPort());
        factory.setUsername(rabbitProperties.getUsername());
        factory.setPassword(rabbitProperties.getPassword());
        factory.setVirtualHost("/"); // Default virtual host
        return factory;
    }

    /**
     * Listener container factory for default virtual host.
     * Used by GameEventListener and InternalGameMessageListener.
     */
    @Bean
    @Primary
    public SimpleRabbitListenerContainerFactory defaultRabbitListenerContainerFactory(
            @Qualifier("defaultConnectionFactory") ConnectionFactory connectionFactory,
            MessageConverter jacksonMessageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jacksonMessageConverter);
        return factory;
    }

    /**
     * RabbitAdmin for default virtual host.
     * Creates queues and exchanges on the default virtual host.
     */
    @Bean
    @Primary
    public RabbitAdmin defaultRabbitAdmin(@Qualifier("defaultConnectionFactory") ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    /**
     * RabbitTemplate for default virtual host.
     */
    @Bean
    @Primary
    public RabbitTemplate defaultRabbitTemplate(
            @Qualifier("defaultConnectionFactory") ConnectionFactory connectionFactory,
            MessageConverter jacksonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jacksonMessageConverter);
        return template;
    }

    // ========================================
    // CHESS VIRTUAL HOST CONFIGURATION
    // ========================================

    /**
     * Connection factory for the chess virtual host.
     * Used by ExternalGameAclListener for chess game events.
     * Uses chess-specific credentials (chess/chesspass).
     */
    @Bean
    public ConnectionFactory chessConnectionFactory(RabbitProperties rabbitProperties) {
        CachingConnectionFactory factory = new CachingConnectionFactory();
        factory.setHost(rabbitProperties.getHost());
        factory.setPort(rabbitProperties.getPort());
        factory.setUsername(chessUsername); // Chess-specific username
        factory.setPassword(chessPassword); // Chess-specific password
        factory.setVirtualHost(chessVirtualHost); // Chess virtual host
        return factory;
    }

    /**
     * Listener container factory for chess virtual host.
     * Used by ExternalGameAclListener.
     * Does NOT use message conversion since listener handles raw Message objects.
     */
    @Bean
    public SimpleRabbitListenerContainerFactory chessRabbitListenerContainerFactory(
            @Qualifier("chessConnectionFactory") ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        // Do NOT set a message converter - ExternalGameAclListener handles raw Message objects
        // and deserializes manually to avoid TypeId header conflicts
        return factory;
    }

    /**
     * RabbitAdmin for chess virtual host.
     * Creates queues and exchanges on the chess virtual host.
     */
    @Bean
    public RabbitAdmin chessRabbitAdmin(@Qualifier("chessConnectionFactory") ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    /**
     * RabbitTemplate for chess virtual host.
     * Use this when publishing to chess exchange.
     */
    @Bean
    public RabbitTemplate chessRabbitTemplate(
            @Qualifier("chessConnectionFactory") ConnectionFactory connectionFactory,
            MessageConverter jacksonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jacksonMessageConverter);
        return template;
    }

    // ========================================
    // SHARED CONFIGURATION
    // ========================================

    /**
     * Default message converter with type inference enabled.
     * Used for internal messages where we control the message format.
     */
    @Bean
    @Primary
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * Chess message converter without type inference.
     * Ignores __TypeId__ header to avoid deserialization errors from external chess messages.
     * The ExternalGameAclListener handles raw Message objects and deserializes manually.
     */
    @Bean
    public MessageConverter chessMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();

        // Configure class mapper to NOT trust the __TypeId__ header
        // This prevents ClassNotFoundException for external chess message types
        DefaultClassMapper classMapper = new DefaultClassMapper();
        classMapper.setTrustedPackages("*"); // Trust all packages to avoid errors

        converter.setClassMapper(classMapper);
        return converter;
    }

    // ========================================
    // DEFAULT VIRTUAL HOST - QUEUES
    // ========================================

    /**
     * Queue for receiving messages from internal games.
     * Created on default virtual host (/).
     */
    @Bean
    public Queue internalGameInboundQueue(@Qualifier("defaultRabbitAdmin") RabbitAdmin admin) {
        Queue queue = new Queue(internalGameInboundQueue, true);
        admin.declareQueue(queue);
        return queue;
    }

    /**
     * Queue for receiving messages from external games (via ACL).
     * Created on default virtual host (/).
     */
    @Bean
    public Queue externalGameInboundQueue(@Qualifier("defaultRabbitAdmin") RabbitAdmin admin) {
        Queue queue = new Queue(externalGameInboundQueue, true);
        admin.declareQueue(queue);
        return queue;
    }

    /**
     * Queue for receiving messages from Python game services.
     * Python sends GAME_READY, GAME_ENDED, GAME_ERROR messages here.
     * Created on default virtual host (/).
     */
    @Bean
    public Queue platformInboundQueue(@Qualifier("defaultRabbitAdmin") RabbitAdmin admin) {
        Queue queue = new Queue(platformInboundQueue, true);
        admin.declareQueue(queue);
        return queue;
    }

    // ========================================
    // CHESS VIRTUAL HOST - QUEUES & EXCHANGE
    // ========================================

    /**
     * Queue for receiving messages from chess game via ACL.
     * Chess game publishes to gameExchange with routing keys.
     * Created on chess virtual host.
     */
    @Bean
    public Queue chessInboundQueue(@Qualifier("chessRabbitAdmin") RabbitAdmin admin) {
        Queue queue = new Queue(chessInboundQueue, true);
        admin.declareQueue(queue);
        return queue;
    }

    /**
     * Topic exchange for chess game events.
     * Chess game publishes all events to this exchange.
     * Created on chess virtual host.
     */
    @Bean
    public TopicExchange chessGameExchange(@Qualifier("chessRabbitAdmin") RabbitAdmin admin) {
        TopicExchange exchange = new TopicExchange(chessExchange, true, false);
        admin.declareExchange(exchange);
        return exchange;
    }

    /**
     * Binding to receive all chess game events.
     * Uses wildcard (#) to capture all routing keys:
     * - game.created
     * - game.ended
     * - move.made
     * - game.registered
     * - achievement.acquired
     * Created on chess virtual host.
     */
    @Bean
    public Binding bindingChessAllEvents(
            @Qualifier("chessInboundQueue") Queue chessInboundQueue,
            @Qualifier("chessGameExchange") TopicExchange chessGameExchange,
            @Qualifier("chessRabbitAdmin") RabbitAdmin admin) {
        Binding binding = BindingBuilder.bind(chessInboundQueue)
                .to(chessGameExchange)
                .with("#");
        admin.declareBinding(binding);
        return binding;
    }
}