package com.cashbank.atm.projection.service;

import com.cashbank.atm.common.domain.Money;
import com.cashbank.atm.common.messaging.Event;
import com.cashbank.atm.common.messaging.MessageEnvelope;
import com.cashbank.atm.common.messaging.events.AccountCreatedEvent;
import com.cashbank.atm.common.messaging.events.MoneyDepositedEvent;
import com.cashbank.atm.common.messaging.events.MoneyWithdrawnEvent;
import com.cashbank.atm.common.messaging.events.WithdrawalRejectedEvent;
import com.cashbank.atm.projection.persistence.BalanceProjectionEntity;
import com.cashbank.atm.projection.persistence.BalanceProjectionRepository;
import com.cashbank.atm.projection.persistence.ProcessedMessageEntity;
import com.cashbank.atm.projection.persistence.ProcessedMessageId;
import com.cashbank.atm.projection.persistence.ProcessedMessageRepository;
import com.cashbank.atm.projection.persistence.StatementProjectionEntity;
import com.cashbank.atm.projection.persistence.StatementProjectionRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventProjectionService {

  private static final Logger log = LoggerFactory.getLogger(EventProjectionService.class);
  private static final String SERVICE_NAME = "projection-service";

  private final BalanceProjectionRepository balanceProjectionRepository;
  private final StatementProjectionRepository statementProjectionRepository;
  private final ProcessedMessageRepository processedMessageRepository;
  private final Clock clock;

  public EventProjectionService(
      BalanceProjectionRepository balanceProjectionRepository,
      StatementProjectionRepository statementProjectionRepository,
      ProcessedMessageRepository processedMessageRepository,
      Clock clock
  ) {
    this.balanceProjectionRepository = balanceProjectionRepository;
    this.statementProjectionRepository = statementProjectionRepository;
    this.processedMessageRepository = processedMessageRepository;
    this.clock = clock;
  }

  @Transactional
  public void project(MessageEnvelope<Event> envelope) {
    /*
     * The read model is a separate representation of the domain optimized for queries.
     *
     * In this demo, the read model is a balance table + a statement table. This makes it easy to
     * serve fast HTTP queries without coupling the API to the processor.
     */
    log.info(
        "Event received. messageId={}, correlationId={}, payloadType={}",
        envelope.metadata().messageId(),
        envelope.metadata().correlationId(),
        envelope.payload().getClass().getSimpleName()
    );

    ProcessedMessageId processedMessageId = new ProcessedMessageId(SERVICE_NAME, envelope.metadata().messageId());
    if (processedMessageRepository.existsById(processedMessageId)) {
      log.info(
          "Event already projected (idempotency). messageId={}, correlationId={}",
          envelope.metadata().messageId(),
          envelope.metadata().correlationId()
      );
      return;
    }

    processedMessageRepository.save(new ProcessedMessageEntity(processedMessageId, clock.instant()));

    switch (envelope.payload()) {
      case AccountCreatedEvent event -> handleAccountCreated(envelope, event);
      case MoneyDepositedEvent event -> handleMoneyDeposited(envelope, event);
      case MoneyWithdrawnEvent event -> handleMoneyWithdrawn(envelope, event);
      case WithdrawalRejectedEvent event -> handleWithdrawalRejected(envelope, event);
      default -> throw new IllegalArgumentException("Unsupported event type: " + envelope.payload().getClass());
    }
  }

  private void handleAccountCreated(MessageEnvelope<Event> envelope, AccountCreatedEvent event) {
    Instant now = clock.instant();
    Money initialDeposit = event.initialDeposit();

    BigDecimal balance = initialDeposit == null ? BigDecimal.ZERO : initialDeposit.amount();
    String currency = initialDeposit == null ? "BRL" : initialDeposit.currency();

    balanceProjectionRepository.save(new BalanceProjectionEntity(event.accountId(), balance, currency, now));

    if (initialDeposit != null && initialDeposit.amount().compareTo(BigDecimal.ZERO) > 0) {
      saveStatementEntry(envelope, event.accountId(), "DEPOSIT", initialDeposit, envelope.metadata().occurredAt());
    }
  }

  private void handleMoneyDeposited(MessageEnvelope<Event> envelope, MoneyDepositedEvent event) {
    Instant now = clock.instant();
    BalanceProjectionEntity balance = balanceProjectionRepository.findById(event.accountId())
        .orElseThrow(() -> new IllegalStateException("Balance projection not found: " + event.accountId()));

    validateCurrency(balance, event.money());

    balance.setBalance(balance.getBalance().add(event.money().amount()));
    balance.setUpdatedAt(now);
    balanceProjectionRepository.save(balance);

    saveStatementEntry(envelope, event.accountId(), "DEPOSIT", event.money(), envelope.metadata().occurredAt());
  }

  private void handleMoneyWithdrawn(MessageEnvelope<Event> envelope, MoneyWithdrawnEvent event) {
    Instant now = clock.instant();
    BalanceProjectionEntity balance = balanceProjectionRepository.findById(event.accountId())
        .orElseThrow(() -> new IllegalStateException("Balance projection not found: " + event.accountId()));

    validateCurrency(balance, event.money());

    balance.setBalance(balance.getBalance().subtract(event.money().amount()));
    balance.setUpdatedAt(now);
    balanceProjectionRepository.save(balance);

    saveStatementEntry(envelope, event.accountId(), "WITHDRAW", event.money(), envelope.metadata().occurredAt());
  }

  private void handleWithdrawalRejected(MessageEnvelope<Event> envelope, WithdrawalRejectedEvent event) {
    Optional<BalanceProjectionEntity> balance = balanceProjectionRepository.findById(event.accountId());
    if (balance.isEmpty()) {
      return;
    }

    validateCurrency(balance.get(), event.money());
    saveStatementEntry(envelope, event.accountId(), "WITHDRAW_REJECTED", event.money(), envelope.metadata().occurredAt());
  }

  private void validateCurrency(BalanceProjectionEntity balance, Money money) {
    if (!balance.getCurrency().equalsIgnoreCase(money.currency())) {
      throw new IllegalArgumentException(
          "Currency mismatch. projectionCurrency=" + balance.getCurrency() + ", eventCurrency=" + money.currency()
      );
    }
  }

  private void saveStatementEntry(
      MessageEnvelope<Event> envelope,
      UUID accountId,
      String type,
      Money money,
      Instant occurredAt
  ) {
    UUID entryId = envelope.metadata().messageId();

    statementProjectionRepository.save(new StatementProjectionEntity(
        entryId,
        accountId,
        type,
        money.amount(),
        money.currency(),
        occurredAt,
        envelope.metadata().correlationId(),
        envelope.metadata().messageId()
    ));
  }
}
