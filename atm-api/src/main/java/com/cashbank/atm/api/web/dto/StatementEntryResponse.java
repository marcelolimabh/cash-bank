package com.cashbank.atm.api.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record StatementEntryResponse(
    String type,
    BigDecimal amount,
    String currency,
    Instant occurredAt,
    UUID correlationId,
    UUID messageId
) {
}

