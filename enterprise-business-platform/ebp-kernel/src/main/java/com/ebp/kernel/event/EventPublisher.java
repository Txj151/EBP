package com.ebp.kernel.event;

public interface EventPublisher {

    void publish(DomainEvent event);
}
