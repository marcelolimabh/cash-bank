package com.cashbank.atm.api.web.dto;

import java.util.UUID;

public record CommandAcceptedResponse(
    UUID accountId,
    UUID messageId,
    UUID correlationId
) {
}

