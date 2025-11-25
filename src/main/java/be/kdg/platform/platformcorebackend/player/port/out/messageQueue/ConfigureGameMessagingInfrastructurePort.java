package be.kdg.platform.platformcorebackend.player.port.out.messageQueue;

import be.kdg.platform.platformcorebackend.player.domain.aggregate.GameMessageQueueConfiguration;

public interface ConfigureGameMessagingInfrastructurePort {

    /**
     * Declare the queues/topics/etc. in the message broker for this game.
     */
    void declareQueues(GameMessageQueueConfiguration configuration);

    /**
     * Remove previously declared queues/topics/etc. for this game.
     */
    void deleteQueues(String inboundChannel, String outboundChannel);
}