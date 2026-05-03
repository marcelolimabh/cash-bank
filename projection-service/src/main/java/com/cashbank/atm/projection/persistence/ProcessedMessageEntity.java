package com.cashbank.atm.projection.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "processed_messages")
public class ProcessedMessageEntity {

  @EmbeddedId
  private ProcessedMessageId id;

  @Column(name = "processed_at", nullable = false)
  private Instant processedAt;

  protected ProcessedMessageEntity() {
  }

  public ProcessedMessageEntity(ProcessedMessageId id, Instant processedAt) {
    this.id = id;
    this.processedAt = processedAt;
  }

  public ProcessedMessageId getId() {
    return id;
  }

  public Instant getProcessedAt() {
    return processedAt;
  }
}

