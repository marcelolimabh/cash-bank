package com.cashbank.atm.common.messaging.events;

import com.cashbank.atm.common.domain.Money;
import com.cashbank.atm.common.messaging.Event;
import java.util.UUID;

/**
 * Event emitted when a withdrawal cannot be applied (for example, insufficient funds).
 *
 * <p>Emitting a rejection as an event makes the system easier to observe because downstream
 * consumers can react to it (notifications, metrics, audits, etc.).</p>
 */
public record WithdrawalRejectedEvent(
    UUID accountId,
    Money money,
    String reason
) implements Event {
}

