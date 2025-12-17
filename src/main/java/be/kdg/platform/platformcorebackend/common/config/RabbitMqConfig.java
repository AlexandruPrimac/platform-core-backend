package be.kdg.platform.platformcorebackend.common.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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

    @Bean
    public AmqpAdmin amqpAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter jacksonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jacksonMessageConverter);
        return template;
    }

    /**
     * Queue for receiving messages from internal games.
     */
    @Bean
    public Queue internalGameInboundQueue() {
        return new Queue(internalGameInboundQueue, true);
    }

    /**
     * Queue for receiving messages from external games (via ACL).
     */
    @Bean
    public Queue externalGameInboundQueue() {
        return new Queue(externalGameInboundQueue, true);
    }

    /**
     * Queue for receiving messages from Python game services.
     * Python sends GAME_READY, GAME_ENDED, GAME_ERROR messages here.
     */
    @Bean
    public Queue platformInboundQueue() {
        return new Queue(platformInboundQueue, true);
    }

    /**
     * Queue for receiving messages from chess game via ACL.
     * Chess game publishes to gameExchange with routing keys.
     */
    @Bean
    public Queue chessInboundQueue() {
        return new Queue(chessInboundQueue, true);
    }

    /**
     * Topic exchange for chess game events.
     * Chess game publishes all events to this exchange.
     */
    @Bean
    public TopicExchange chessGameExchange() {
        return new TopicExchange(chessExchange, true, false);
    }

    /**
     * Binding to receive all chess game events.
     * Uses wildcard (#) to capture all routing keys:
     * - game.created
     * - game.ended
     * - move.made
     * - game.registered
     * - achievement.acquired
     */
    @Bean
    public Binding bindingChessAllEvents(Queue chessInboundQueue, TopicExchange chessGameExchange) {
        return BindingBuilder.bind(chessInboundQueue)
                .to(chessGameExchange)
                .with("#");
    }
}