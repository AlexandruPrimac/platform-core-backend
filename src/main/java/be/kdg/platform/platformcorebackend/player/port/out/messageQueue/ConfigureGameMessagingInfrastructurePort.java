package be.kdg.platform.platformcorebackend.player.port.out.messageQueue;

import java.util.UUID;

/**
 * Port interface for configure game messaging infrastructure operations.
 */
public interface ConfigureGameMessagingInfrastructurePort {

    /**
     * Declare the queues/topics/etc. in the message broker for this game.
     */
    void declareQueues(UUID gameId, String inboundChannel, String outboundChannel);

    /**
     * Remove previously declared queues/topics/etc. for this game.
     */
    void deleteQueues(String inboundChannel, String outboundChannel);
}