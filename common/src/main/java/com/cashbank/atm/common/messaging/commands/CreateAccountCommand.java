package com.cashbank.atm.common.messaging.commands;

import com.cashbank.atm.common.domain.Money;
import com.cashbank.atm.common.messaging.Command;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Creates a new account.
 *
 * <p>This command is produced by the API and consumed by the transaction processor.</p>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateAccountCommand(
    @NotNull UUID accountId,
    @Valid Money initialDeposit
) implements Command {
}

