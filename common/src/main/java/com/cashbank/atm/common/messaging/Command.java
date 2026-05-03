package com.cashbank.atm.common.messaging;

import com.cashbank.atm.common.messaging.commands.CreateAccountCommand;
import com.cashbank.atm.common.messaging.commands.DepositCommand;
import com.cashbank.atm.common.messaging.commands.WithdrawCommand;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Marker interface for commands.
 *
 * <p>A command is an instruction: "do something". Commands are typically produced by APIs and
 * consumed by a processor that validates business rules and emits domain events.</p>
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = CreateAccountCommand.class, name = "CREATE_ACCOUNT"),
    @JsonSubTypes.Type(value = DepositCommand.class, name = "DEPOSIT"),
    @JsonSubTypes.Type(value = WithdrawCommand.class, name = "WITHDRAW")
})
public interface Command {
}
