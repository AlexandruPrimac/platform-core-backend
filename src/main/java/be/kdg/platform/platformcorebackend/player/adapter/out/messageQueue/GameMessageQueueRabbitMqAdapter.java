package be.kdg.platform.platformcorebackend.player.adapter.out.messageQueue;

import be.kdg.platform.platformcorebackend.player.port.out.messageQueue.ConfigureGameMessagingInfrastructurePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Queue;
import org.springframework.stereotype.Service;

import java.util.UUID;
/**
 * Adapter for game message queue rabbit mq persistence.
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class GameMessageQueueRabbitMqAdapter implements ConfigureGameMessagingInfrastructurePort {

    private final AmqpAdmin amqpAdmin;

    @Override
    public void declareQueues(UUID gameId, String inboundChannel, String outboundChannel) {
        try {
            log.info("Declaring RabbitMQ queues for game {}: in='{}', out='{}'",
                    gameId, inboundChannel, outboundChannel);

            amqpAdmin.declareQueue(new Queue(inboundChannel, true));
            amqpAdmin.declareQueue(new Queue(outboundChannel, true));
        } catch (AmqpException ex) {
            // This is what will surface as "misconfigured queue" to the admin
            throw new IllegalStateException(
                    "Failed to declare message queues for game " + gameId, ex);
        }
    }

    @Override
    public void deleteQueues(String inboundChannel, String outboundChannel) {
        try {
            log.info("Deleting RabbitMQ queues: in='{}', out='{}'", inboundChannel, outboundChannel);

            amqpAdmin.deleteQueue(inboundChannel);
            amqpAdmin.deleteQueue(outboundChannel);
        } catch (AmqpException ex) {
            throw new IllegalStateException(
                    "Failed to delete message queues '" + inboundChannel + "' and '" + outboundChannel + "'", ex);
        }
    }
}