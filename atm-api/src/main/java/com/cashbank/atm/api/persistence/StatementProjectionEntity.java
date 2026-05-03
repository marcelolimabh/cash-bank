package com.cashbank.atm.api.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "statement_projection")
public class StatementProjectionEntity {

  @Id
  @Column(name = "entry_id", nullable = false)
  private UUID entryId;

  @Column(name = "account_id", nullable = false)
  private UUID accountId;

  @Column(name = "type", nullable = false, length = 50)
  private String type;

  @Column(name = "amount", nullable = false, precision = 19, scale = 2)
  private BigDecimal amount;

  @Column(name = "currency", nullable = false, length = 3)
  private String currency;

  @Column(name = "occurred_at", nullable = false)
  private Instant occurredAt;

  @Column(name = "correlation_id", nullable = false)
  private UUID correlationId;

  @Column(name = "message_id", nullable = false, unique = true)
  private UUID messageId;

  protected StatementProjectionEntity() {
  }

  public UUID getEntryId() {
    return entryId;
  }

  public UUID getAccountId() {
    return accountId;
  }

  public String getType() {
    return type;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public String getCurrency() {
    return currency;
  }

  public Instant getOccurredAt() {
    return occurredAt;
  }

  public UUID getCorrelationId() {
    return correlationId;
  }

  public UUID getMessageId() {
    return messageId;
  }
}

