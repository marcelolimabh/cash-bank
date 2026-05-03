package com.cashbank.atm.common.domain;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Value object representing a monetary amount.
 *
 * <p>This demo keeps money intentionally simple (amount + currency). Real systems normally require
 * stricter rules around scale, rounding, and currency conversions.</p>
 */
public record Money(
    @NotNull @DecimalMin("0.01") BigDecimal amount,
    @NotBlank String currency
) {
}

