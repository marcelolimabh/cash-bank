package com.cashbank.atm.common.messaging;

import com.cashbank.atm.common.messaging.events.AccountCreatedEvent;
import com.cashbank.atm.common.messaging.events.MoneyDepositedEvent;
import com.cashbank.atm.common.messaging.events.MoneyWithdrawnEvent;
import com.cashbank.atm.common.messaging.events.WithdrawalRejectedEvent;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Marker interface for domain events.
 *
 * <p>An event represents something that already happened in the domain, such as "money was
 * deposited". Events are immutable facts.</p>
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = AccountCreatedEvent.class, name = "ACCOUNT_CREATED"),
    @JsonSubTypes.Type(value = MoneyDepositedEvent.class, name = "MONEY_DEPOSITED"),
    @JsonSubTypes.Type(value = MoneyWithdrawnEvent.class, name = "MONEY_WITHDRAWN"),
    @JsonSubTypes.Type(value = WithdrawalRejectedEvent.class, name = "WITHDRAWAL_REJECTED")
})
public interface Event {
}
