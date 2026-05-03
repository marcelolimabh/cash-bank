package com.cashbank.atm.api.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BalanceProjectionRepository extends JpaRepository<BalanceProjectionEntity, UUID> {
}

