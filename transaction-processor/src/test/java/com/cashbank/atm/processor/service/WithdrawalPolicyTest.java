package com.cashbank.atm.processor.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class WithdrawalPolicyTest {

  @Test
  void shouldAllowWithdrawWhenBalanceIsEnough() {
    assertTrue(WithdrawalPolicy.canWithdraw(new BigDecimal("100.00"), new BigDecimal("99.99")));
  }

  @Test
  void shouldAllowWithdrawWhenBalanceIsEqual() {
    assertTrue(WithdrawalPolicy.canWithdraw(new BigDecimal("100.00"), new BigDecimal("100.00")));
  }

  @Test
  void shouldRejectWithdrawWhenBalanceIsNotEnough() {
    assertFalse(WithdrawalPolicy.canWithdraw(new BigDecimal("100.00"), new BigDecimal("100.01")));
  }
}

