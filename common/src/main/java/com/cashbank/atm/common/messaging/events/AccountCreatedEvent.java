package com.cashbank.atm.common.messaging.events;

import com.cashbank.atm.common.domain.Money;
import com.cashbank.atm.common.messaging.Event;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.UUID;

/**
 * Event emitted after an account is created.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AccountCreatedEvent(
    UUID accountId,
    Money initialDeposit
) implements Event {
}

