package be.kdg.platform.platformcorebackend.common.events;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Spring implementation of DomainEventPublisher that integrates with Spring Modulith.
 * Uses Spring's ApplicationEventPublisher to publish events which are then
 * automatically handled by Spring Modulith for cross-module communication.
 */
@Component
public class SpringDomainEventPublisher implements DomainEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public SpringDomainEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publishAll(List<? extends DomainEvent> events) {
        events.forEach(applicationEventPublisher::publishEvent);
    }

    /**
     * Convenience method to publish a single event
     */
    public void publish(DomainEvent event) {
        applicationEventPublisher.publishEvent(event);
    }
}
