package com.cashbank.atm.common.messaging.commands;

import com.cashbank.atm.common.domain.Money;
import com.cashbank.atm.common.messaging.Command;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Deposits money into an account.
 */
public record DepositCommand(
    @NotNull UUID accountId,
    @NotNull @Valid Money money
) implements Command {
}

