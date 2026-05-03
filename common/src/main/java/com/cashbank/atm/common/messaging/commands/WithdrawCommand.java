package com.cashbank.atm.common.messaging.commands;

import com.cashbank.atm.common.domain.Money;
import com.cashbank.atm.common.messaging.Command;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Withdraws money from an account.
 */
public record WithdrawCommand(
    @NotNull UUID accountId,
    @NotNull @Valid Money money
) implements Command {
}

