package com.cashbank.atm.projection.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "balance_projection")
public class BalanceProjectionEntity {

  @Id
  @Column(name = "account_id", nullable = false)
  private UUID accountId;

  @Column(name = "balance", nullable = false, precision = 19, scale = 2)
  private BigDecimal balance;

  @Column(name = "currency", nullable = false, length = 3)
  private String currency;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected BalanceProjectionEntity() {
  }

  public BalanceProjectionEntity(UUID accountId, BigDecimal balance, String currency, Instant updatedAt) {
    this.accountId = accountId;
    this.balance = balance;
    this.currency = currency;
    this.updatedAt = updatedAt;
  }

  public UUID getAccountId() {
    return accountId;
  }

  public BigDecimal getBalance() {
    return balance;
  }

  public void setBalance(BigDecimal balance) {
    this.balance = balance;
  }

  public String getCurrency() {
    return currency;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
  }
}

