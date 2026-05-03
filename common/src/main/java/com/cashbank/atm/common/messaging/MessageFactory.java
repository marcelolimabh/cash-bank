package com.cashbank.atm.common.messaging;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

/**
 * Creates message envelopes following the project conventions.
 */
public final class MessageFactory {

  private static final int CURRENT_SCHEMA_VERSION = 1;

  private MessageFactory() {
  }

  public static <T> MessageEnvelope<T> newRootMessage(UUID correlationId, T payload, Clock clock) {
    Instant now = clock.instant();
    return new MessageEnvelope<>(
        new MessageMetadata(
            UUID.randomUUID(),
            correlationId,
            null,
            now,
            CURRENT_SCHEMA_VERSION
        ),
        payload
    );
  }

  public static <T> MessageEnvelope<T> newChildMessage(UUID correlationId, UUID causationId, T payload, Clock clock) {
    Instant now = clock.instant();
    return new MessageEnvelope<>(
        new MessageMetadata(
            UUID.randomUUID(),
            correlationId,
            causationId,
            now,
            CURRENT_SCHEMA_VERSION
        ),
        payload
    );
  }
}

