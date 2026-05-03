package com.cashbank.atm.projection.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatementProjectionRepository extends JpaRepository<StatementProjectionEntity, UUID> {

  List<StatementProjectionEntity> findByAccountIdOrderByOccurredAtDesc(UUID accountId);
}

