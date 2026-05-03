package com.cashbank.atm.projection.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class ProcessedMessageId implements Serializable {

  @Column(name = "service", nullable = false)
  private String service;

  @Column(name = "message_id", nullable = false)
  private UUID messageId;

  protected ProcessedMessageId() {
  }

  public ProcessedMessageId(String service, UUID messageId) {
    this.service = service;
    this.messageId = messageId;
  }

  public String getService() {
    return service;
  }

  public UUID getMessageId() {
    return messageId;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ProcessedMessageId that = (ProcessedMessageId) o;
    return Objects.equals(service, that.service) && Objects.equals(messageId, that.messageId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(service, messageId);
  }
}

