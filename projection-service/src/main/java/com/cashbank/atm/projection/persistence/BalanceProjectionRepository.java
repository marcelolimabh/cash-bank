package com.cashbank.atm.projection.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BalanceProjectionRepository extends JpaRepository<BalanceProjectionEntity, UUID> {
}

