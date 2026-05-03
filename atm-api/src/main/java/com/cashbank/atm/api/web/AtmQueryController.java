package com.cashbank.atm.api.web;

import com.cashbank.atm.api.persistence.BalanceProjectionEntity;
import com.cashbank.atm.api.persistence.BalanceProjectionRepository;
import com.cashbank.atm.api.persistence.StatementProjectionRepository;
import com.cashbank.atm.api.web.dto.BalanceResponse;
import com.cashbank.atm.api.web.dto.StatementEntryResponse;
import com.cashbank.atm.api.web.dto.StatementResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-side REST endpoints.
 *
 * <p>These endpoints read from the materialized views (projections) stored in PostgreSQL. This
 * makes reads fast and decouples the API from the asynchronous command processing.</p>
 */
@RestController
@RequestMapping("/api/v1/accounts")
public class AtmQueryController {

  private final BalanceProjectionRepository balanceRepository;
  private final StatementProjectionRepository statementRepository;

  public AtmQueryController(
      BalanceProjectionRepository balanceRepository,
      StatementProjectionRepository statementRepository
  ) {
    this.balanceRepository = balanceRepository;
    this.statementRepository = statementRepository;
  }

  @GetMapping("/{accountId}/balance")
  public ResponseEntity<BalanceResponse> getBalance(@PathVariable UUID accountId) {
    return balanceRepository.findById(accountId)
        .map(this::toBalanceResponse)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @GetMapping("/{accountId}/statement")
  public ResponseEntity<StatementResponse> getStatement(@PathVariable UUID accountId) {
    BalanceProjectionEntity balance = balanceRepository.findById(accountId).orElse(null);
    if (balance == null) {
      return ResponseEntity.notFound().build();
    }

    List<StatementEntryResponse> entries = statementRepository.findByAccountIdOrderByOccurredAtDesc(accountId).stream()
        .map(e -> new StatementEntryResponse(
            e.getType(),
            e.getAmount(),
            e.getCurrency(),
            e.getOccurredAt(),
            e.getCorrelationId(),
            e.getMessageId()
        ))
        .toList();

    return ResponseEntity.ok(new StatementResponse(
        accountId,
        balance.getBalance(),
        balance.getCurrency(),
        balance.getUpdatedAt(),
        entries
    ));
  }

  private BalanceResponse toBalanceResponse(BalanceProjectionEntity entity) {
    return new BalanceResponse(
        entity.getAccountId(),
        entity.getBalance(),
        entity.getCurrency(),
        entity.getUpdatedAt()
    );
  }
}
