package com.ebp.kernel.event;

import java.time.Instant;

public interface DomainEvent {

    String eventType();

    Instant occurredAt();
}
