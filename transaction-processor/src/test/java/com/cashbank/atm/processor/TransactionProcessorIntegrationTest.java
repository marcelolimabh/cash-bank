package com.cashbank.atm.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cashbank.atm.common.domain.Money;
import com.cashbank.atm.common.messaging.Command;
import com.cashbank.atm.common.messaging.Event;
import com.cashbank.atm.common.messaging.MessageEnvelope;
import com.cashbank.atm.common.messaging.MessageFactory;
import com.cashbank.atm.common.messaging.TopicNames;
import com.cashbank.atm.common.messaging.commands.CreateAccountCommand;
import com.cashbank.atm.common.messaging.events.AccountCreatedEvent;
import com.cashbank.atm.processor.persistence.AccountEntity;
import com.cashbank.atm.processor.persistence.AccountRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(classes = TransactionProcessorApplication.class)
@EnabledIfSystemProperty(named = "runITs", matches = "true")
class TransactionProcessorIntegrationTest {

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
    registry.add("spring.kafka.consumer.group-id", () -> "transaction-processor-it");
  }

  @Autowired
  KafkaTemplate<String, Object> kafkaTemplate;

  @Autowired
  AccountRepository accountRepository;

  @Test
  void shouldProcessCreateAccountCommandAndPublishEvents() {
    UUID accountId = UUID.randomUUID();
    UUID correlationId = UUID.randomUUID();

    CreateAccountCommand command = new CreateAccountCommand(
        accountId,
        new Money(new BigDecimal("100.00"), "BRL")
    );

    MessageEnvelope<Command> envelope = MessageFactory.newRootMessage(correlationId, command, Clock.systemUTC());
    kafkaTemplate.send(TopicNames.COMMANDS_TOPIC, accountId.toString(), envelope);

    AccountEntity account = waitForAccount(accountId, Duration.ofSeconds(10));
    assertNotNull(account);
    assertEquals(new BigDecimal("100.00"), account.getBalance());

    List<ConsumerRecord<String, MessageEnvelope<Event>>> records = readEvents(Duration.ofSeconds(10));
    assertTrue(records.stream().anyMatch(r -> r.value().payload() instanceof AccountCreatedEvent));
  }

  private AccountEntity waitForAccount(UUID accountId, Duration timeout) {
    long deadline = System.currentTimeMillis() + timeout.toMillis();
    while (System.currentTimeMillis() < deadline) {
      AccountEntity account = accountRepository.findById(accountId).orElse(null);
      if (account != null) {
        return account;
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

  private List<ConsumerRecord<String, MessageEnvelope<Event>>> readEvents(Duration timeout) {
    Map<String, Object> props = KafkaTestUtils.consumerProps("events-it", "false", kafka.getBootstrapServers());
    props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

    JsonDeserializer<MessageEnvelope<Event>> deserializer = new JsonDeserializer<>(new TypeReference<>() {
    });
    deserializer.addTrustedPackages("com.cashbank.atm.common");
    deserializer.setUseTypeHeaders(false);

    DefaultKafkaConsumerFactory<String, MessageEnvelope<Event>> consumerFactory =
        new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);

    Consumer<String, MessageEnvelope<Event>> consumer = consumerFactory.createConsumer();
    consumer.subscribe(List.of(TopicNames.EVENTS_TOPIC));

    long deadline = System.currentTimeMillis() + timeout.toMillis();

    try {
      List<ConsumerRecord<String, MessageEnvelope<Event>>> collected = new java.util.ArrayList<>();
      while (System.currentTimeMillis() < deadline && collected.size() < 2) {
        var records = consumer.poll(Duration.ofMillis(500));
        records.forEach(collected::add);
      }
      return collected;
    } finally {
      consumer.close();
    }
  }
}
