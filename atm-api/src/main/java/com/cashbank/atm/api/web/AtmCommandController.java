package com.cashbank.atm.api.web;

import com.cashbank.atm.api.messaging.CommandPublisher;
import com.cashbank.atm.api.web.dto.CommandAcceptedResponse;
import com.cashbank.atm.api.web.dto.CreateAccountRequest;
import com.cashbank.atm.common.domain.Money;
import com.cashbank.atm.common.messaging.Command;
import com.cashbank.atm.common.messaging.MessageEnvelope;
import com.cashbank.atm.common.messaging.MessageFactory;
import com.cashbank.atm.common.messaging.commands.CreateAccountCommand;
import com.cashbank.atm.common.messaging.commands.DepositCommand;
import com.cashbank.atm.common.messaging.commands.WithdrawCommand;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Clock;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Write-side REST endpoints.
 *
 * <p>These endpoints do not execute business rules directly. Instead, they publish commands to
 * Kafka and return immediately (202 Accepted). The actual processing happens asynchronously in
 * the {@code transaction-processor} application.</p>
 */
@RestController
@RequestMapping("/api/v1/accounts")
public class AtmCommandController {

  private final CommandPublisher commandPublisher;
  private final Clock clock;

  public AtmCommandController(CommandPublisher commandPublisher, Clock clock) {
    this.commandPublisher = commandPublisher;
    this.clock = clock;
  }

  @PostMapping
  public ResponseEntity<CommandAcceptedResponse> createAccount(
      HttpServletRequest servletRequest,
      @Valid @RequestBody(required = false) CreateAccountRequest request
  ) {
    UUID accountId = UUID.randomUUID();
    UUID correlationId = (UUID) servletRequest.getAttribute("correlationId");

    CreateAccountCommand command = new CreateAccountCommand(
        accountId,
        request == null ? null : request.initialDeposit()
    );

    MessageEnvelope<Command> envelope = MessageFactory.newRootMessage(correlationId, command, clock);
    commandPublisher.publish(accountId, envelope);

    return ResponseEntity.accepted().body(new CommandAcceptedResponse(
        accountId,
        envelope.metadata().messageId(),
        envelope.metadata().correlationId()
    ));
  }

  @PostMapping("/{accountId}/deposit")
  public ResponseEntity<CommandAcceptedResponse> deposit(
      @PathVariable UUID accountId,
      HttpServletRequest servletRequest,
      @Valid @RequestBody Money money
  ) {
    UUID correlationId = (UUID) servletRequest.getAttribute("correlationId");

    DepositCommand command = new DepositCommand(accountId, money);
    MessageEnvelope<Command> envelope = MessageFactory.newRootMessage(correlationId, command, clock);
    commandPublisher.publish(accountId, envelope);

    return ResponseEntity.accepted().body(new CommandAcceptedResponse(
        accountId,
        envelope.metadata().messageId(),
        envelope.metadata().correlationId()
    ));
  }

  @PostMapping("/{accountId}/withdraw")
  public ResponseEntity<CommandAcceptedResponse> withdraw(
      @PathVariable UUID accountId,
      HttpServletRequest servletRequest,
      @Valid @RequestBody Money money
  ) {
    UUID correlationId = (UUID) servletRequest.getAttribute("correlationId");

    WithdrawCommand command = new WithdrawCommand(accountId, money);
    MessageEnvelope<Command> envelope = MessageFactory.newRootMessage(correlationId, command, clock);
    commandPublisher.publish(accountId, envelope);

    return ResponseEntity.accepted().body(new CommandAcceptedResponse(
        accountId,
        envelope.metadata().messageId(),
        envelope.metadata().correlationId()
    ));
  }

}
