package com.cashbank.atm.processor.service;

import com.cashbank.atm.common.domain.Money;
import com.cashbank.atm.common.messaging.Command;
import com.cashbank.atm.common.messaging.Event;
import com.cashbank.atm.common.messaging.MessageEnvelope;
import com.cashbank.atm.common.messaging.MessageFactory;
import com.cashbank.atm.common.messaging.commands.CreateAccountCommand;
import com.cashbank.atm.common.messaging.commands.DepositCommand;
import com.cashbank.atm.common.messaging.commands.WithdrawCommand;
import com.cashbank.atm.common.messaging.events.AccountCreatedEvent;
import com.cashbank.atm.common.messaging.events.MoneyDepositedEvent;
import com.cashbank.atm.common.messaging.events.MoneyWithdrawnEvent;
import com.cashbank.atm.common.messaging.events.WithdrawalRejectedEvent;
import com.cashbank.atm.processor.messaging.EventPublisher;
import com.cashbank.atm.processor.persistence.AccountEntity;
import com.cashbank.atm.processor.persistence.AccountRepository;
import com.cashbank.atm.processor.persistence.ProcessedMessageEntity;
import com.cashbank.atm.processor.persistence.ProcessedMessageId;
import com.cashbank.atm.processor.persistence.ProcessedMessageRepository;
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
public class CommandProcessingService {

  private static final Logger log = LoggerFactory.getLogger(CommandProcessingService.class);
  private static final String SERVICE_NAME = "transaction-processor";

  private final AccountRepository accountRepository;
  private final ProcessedMessageRepository processedMessageRepository;
  private final EventPublisher eventPublisher;
  private final Clock clock;

  public CommandProcessingService(
      AccountRepository accountRepository,
      ProcessedMessageRepository processedMessageRepository,
      EventPublisher eventPublisher,
      Clock clock
  ) {
    this.accountRepository = accountRepository;
    this.processedMessageRepository = processedMessageRepository;
    this.eventPublisher = eventPublisher;
    this.clock = clock;
  }

  @Transactional
  public void process(MessageEnvelope<Command> envelope) {
    /*
     * This method is the heart of the write side.
     *
     * It applies business rules and emits events. It is transactional mainly for database writes
     * (account state + idempotency marker). Kafka publication happens after the DB work is done
     * (at-least-once). Idempotency protects us from duplicates.
     */
    log.info(
        "Command received. messageId={}, correlationId={}, payloadType={}",
        envelope.metadata().messageId(),
        envelope.metadata().correlationId(),
        envelope.payload().getClass().getSimpleName()
    );

    ProcessedMessageId processedMessageId = new ProcessedMessageId(SERVICE_NAME, envelope.metadata().messageId());
    if (processedMessageRepository.existsById(processedMessageId)) {
      log.info(
          "Command already processed (idempotency). messageId={}, correlationId={}",
          envelope.metadata().messageId(),
          envelope.metadata().correlationId()
      );
      return;
    }

    processedMessageRepository.save(new ProcessedMessageEntity(processedMessageId, clock.instant()));

    switch (envelope.payload()) {
      case CreateAccountCommand cmd -> handleCreateAccount(envelope, cmd);
      case DepositCommand cmd -> handleDeposit(envelope, cmd);
      case WithdrawCommand cmd -> handleWithdraw(envelope, cmd);
      default -> throw new IllegalArgumentException("Unsupported command type: " + envelope.payload().getClass());
    }
  }

  private void handleCreateAccount(MessageEnvelope<Command> envelope, CreateAccountCommand command) {
    Instant now = clock.instant();

    Optional<AccountEntity> existing = accountRepository.findById(command.accountId());
    if (existing.isPresent()) {
      return;
    }

    Money initialDeposit = command.initialDeposit();
    BigDecimal balance = initialDeposit == null ? BigDecimal.ZERO : initialDeposit.amount();
    String currency = initialDeposit == null ? "BRL" : initialDeposit.currency();

    accountRepository.save(new AccountEntity(command.accountId(), balance, currency, now, now));

    AccountCreatedEvent event = new AccountCreatedEvent(command.accountId(), initialDeposit);
    publishChildEvent(envelope, command.accountId(), event);
  }

  private void handleDeposit(MessageEnvelope<Command> envelope, DepositCommand command) {
    Instant now = clock.instant();
    AccountEntity account = accountRepository.findById(command.accountId())
        .orElseThrow(() -> new IllegalStateException("Account not found: " + command.accountId()));

    validateCurrency(account, command.money());

    account.setBalance(account.getBalance().add(command.money().amount()));
    account.setUpdatedAt(now);
    accountRepository.save(account);

    MoneyDepositedEvent event = new MoneyDepositedEvent(command.accountId(), command.money());
    publishChildEvent(envelope, command.accountId(), event);
  }

  private void handleWithdraw(MessageEnvelope<Command> envelope, WithdrawCommand command) {
    Instant now = clock.instant();
    AccountEntity account = accountRepository.findById(command.accountId())
        .orElseThrow(() -> new IllegalStateException("Account not found: " + command.accountId()));

    validateCurrency(account, command.money());

    if (!WithdrawalPolicy.canWithdraw(account.getBalance(), command.money().amount())) {
      WithdrawalRejectedEvent event = new WithdrawalRejectedEvent(
          command.accountId(),
          command.money(),
          "INSUFFICIENT_FUNDS"
      );
      publishChildEvent(envelope, command.accountId(), event);
      return;
    }

    account.setBalance(account.getBalance().subtract(command.money().amount()));
    account.setUpdatedAt(now);
    accountRepository.save(account);

    MoneyWithdrawnEvent event = new MoneyWithdrawnEvent(command.accountId(), command.money());
    publishChildEvent(envelope, command.accountId(), event);
  }

  private void validateCurrency(AccountEntity account, Money money) {
    if (!account.getCurrency().equalsIgnoreCase(money.currency())) {
      throw new IllegalArgumentException(
          "Currency mismatch. accountCurrency=" + account.getCurrency() + ", requestedCurrency=" + money.currency()
      );
    }
  }

  private void publishChildEvent(MessageEnvelope<Command> commandEnvelope, UUID accountId, Event event) {
    MessageEnvelope<Event> eventEnvelope = MessageFactory.newChildMessage(
        commandEnvelope.metadata().correlationId(),
        commandEnvelope.metadata().messageId(),
        event,
        clock
    );
    eventPublisher.publish(accountId, eventEnvelope);
  }
}
