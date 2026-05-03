package com.cashbank.atm.projection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.cashbank.atm.common.domain.Money;
import com.cashbank.atm.common.messaging.Event;
import com.cashbank.atm.common.messaging.MessageEnvelope;
import com.cashbank.atm.common.messaging.MessageFactory;
import com.cashbank.atm.common.messaging.TopicNames;
import com.cashbank.atm.common.messaging.events.AccountCreatedEvent;
import com.cashbank.atm.common.messaging.events.MoneyDepositedEvent;
import com.cashbank.atm.projection.persistence.BalanceProjectionEntity;
import com.cashbank.atm.projection.persistence.BalanceProjectionRepository;
import com.cashbank.atm.projection.persistence.StatementProjectionRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(classes = ProjectionServiceApplication.class)
@EnabledIfSystemProperty(named = "runITs", matches = "true")
class ProjectionServiceIntegrationTest {

  @Container
  static final KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.6.1"));

  @Container
  static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:16"))
      .withDatabaseName("atm")
      .withUsername("atm")
      .withPassword("atm");

  @DynamicPropertySource
  static void properties(DynamicPropertyRegistry registry) {
    registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
    registry.add("spring.kafka.consumer.auto-offset-reset", () -> "earliest");
    registry.add("spring.kafka.consumer.group-id", () -> "projection-service-it");
  }

  @Autowired
  KafkaTemplate<String, Object> kafkaTemplate;

  @Autowired
  BalanceProjectionRepository balanceRepository;

  @Autowired
  StatementProjectionRepository statementRepository;

  @Test
  void shouldProjectEventsToReadModel() {
    UUID accountId = UUID.randomUUID();
    UUID correlationId = UUID.randomUUID();

    MessageEnvelope<Event> created = MessageFactory.newRootMessage(
        correlationId,
        new AccountCreatedEvent(accountId, new Money(new BigDecimal("100.00"), "BRL")),
        Clock.systemUTC()
    );
    kafkaTemplate.send(TopicNames.EVENTS_TOPIC, accountId.toString(), created);

    MessageEnvelope<Event> deposited = MessageFactory.newRootMessage(
        correlationId,
        new MoneyDepositedEvent(accountId, new Money(new BigDecimal("50.00"), "BRL")),
        Clock.systemUTC()
    );
    kafkaTemplate.send(TopicNames.EVENTS_TOPIC, accountId.toString(), deposited);

    BalanceProjectionEntity projection = waitForBalance(accountId, Duration.ofSeconds(10));
    assertNotNull(projection);
    assertEquals(new BigDecimal("150.00"), projection.getBalance());
    assertEquals(2, statementRepository.findByAccountIdOrderByOccurredAtDesc(accountId).size());
  }

  private BalanceProjectionEntity waitForBalance(UUID accountId, Duration timeout) {
    long deadline = System.currentTimeMillis() + timeout.toMillis();
    while (System.currentTimeMillis() < deadline) {
      BalanceProjectionEntity balance = balanceRepository.findById(accountId).orElse(null);
      if (balance != null) {
        return balance;
      }
      try {
        Thread.sleep(200);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException(e);
      }
    }
    return null;
  }
}
