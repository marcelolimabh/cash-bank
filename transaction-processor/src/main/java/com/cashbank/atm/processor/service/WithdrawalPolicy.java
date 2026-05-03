package com.cashbank.atm.processor.service;

import java.math.BigDecimal;

public final class WithdrawalPolicy {

  private WithdrawalPolicy() {
  }

  public static boolean canWithdraw(BigDecimal currentBalance, BigDecimal requestedAmount) {
    return currentBalance.compareTo(requestedAmount) >= 0;
  }
}

