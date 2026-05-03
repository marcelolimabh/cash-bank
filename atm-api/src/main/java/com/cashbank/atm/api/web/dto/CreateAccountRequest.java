package com.cashbank.atm.api.web.dto;

import com.cashbank.atm.common.domain.Money;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateAccountRequest(
    @Valid Money initialDeposit
) {
}

