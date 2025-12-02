package be.kdg.platform.platformcorebackend.common.events;

import java.util.List;

public interface DomainEventPublisher {
    void publishAll(List<? extends DomainEvent> events);
}
