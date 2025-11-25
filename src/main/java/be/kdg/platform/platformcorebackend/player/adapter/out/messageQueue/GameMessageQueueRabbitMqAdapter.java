package be.kdg.platform.platformcorebackend.player.adapter.out.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessageQueueConfiguration;
import be.kdg.platform.platformcorebackend.player.port.out.messageQueue.ConfigureGameMessagingInfrastructurePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Queue;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameMessageQueueRabbitMqAdapter implements ConfigureGameMessagingInfrastructurePort {

    private final AmqpAdmin amqpAdmin;

    @Override
    public void declareQueues(GameMessageQueueConfiguration configuration) {
        String inbound = configuration.getInboundChannel();
        String outbound = configuration.getOutboundChannel();

        try {
            log.info("Declaring RabbitMQ queues for game {}: in='{}', out='{}'",
                    configuration.getGameId().id(), inbound, outbound);

            amqpAdmin.declareQueue(new Queue(inbound, true));
            amqpAdmin.declareQueue(new Queue(outbound, true));
        } catch (AmqpException ex) {
            // This is what will surface as "misconfigured queue" to the admin
            throw new IllegalStateException(
                    "Failed to declare message queues for game " + configuration.getGameId().id(), ex);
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