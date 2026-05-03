package com.cashbank.atm.common.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Wrapper that standardizes how payloads travel through Kafka.
 *
 * <p>The payload itself is a Command or Event. The envelope adds metadata that is critical for
 * correlation (tracing), idempotency, and debugging.</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MessageEnvelope<T>(
    MessageMetadata metadata,
    T payload
) {
}

