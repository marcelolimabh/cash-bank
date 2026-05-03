package com.cashbank.atm.common.messaging.events;

import com.cashbank.atm.common.domain.Money;
import com.cashbank.atm.common.messaging.Event;
import java.util.UUID;

/**
 * Event emitted after a withdrawal is applied.
 */
public record MoneyWithdrawnEvent(
    UUID accountId,
    Money money
) implements Event {
}

