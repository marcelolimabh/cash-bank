package com.cashbank.atm.common.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.UUID;

/**
 * Standard metadata that travels with every command/event.
 *
 * <p>This is the minimum set of fields that makes observability and troubleshooting easy in an
 * event-driven system.</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MessageMetadata(
    UUID messageId,
    UUID correlationId,
    UUID causationId,
    Instant occurredAt,
    int schemaVersion
) {
}

