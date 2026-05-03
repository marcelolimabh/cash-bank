package com.cashbank.atm.api.messaging;

import com.cashbank.atm.common.messaging.Command;
import com.cashbank.atm.common.messaging.MessageEnvelope;
import com.cashbank.atm.common.messaging.TopicNames;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

@Component
public class CommandPublisher {

  private static final Logger log = LoggerFactory.getLogger(CommandPublisher.class);

  private final KafkaTemplate<String, Object> kafkaTemplate;

  public CommandPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  /**
   * Publishes a command message to Kafka using {@code accountId} as the key.
   *
   * <p>Using the account id as key keeps message order per account, which simplifies processing
   * and projection updates.</p>
   */
  public CompletableFuture<SendResult<String, Object>> publish(UUID accountId, MessageEnvelope<Command> command) {
    ProducerRecord<String, Object> record = new ProducerRecord<>(
        TopicNames.COMMANDS_TOPIC,
        accountId.toString(),
        command
    );

    record.headers().add("messageId", command.metadata().messageId().toString().getBytes(StandardCharsets.UTF_8));
    record.headers().add("correlationId", command.metadata().correlationId().toString().getBytes(StandardCharsets.UTF_8));

    if (command.metadata().causationId() != null) {
      record.headers().add("causationId", command.metadata().causationId().toString().getBytes(StandardCharsets.UTF_8));
    }

    CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(record);

    future.whenComplete((result, error) -> {
      if (error != null) {
        log.error(
            "Failed to publish command. topic={}, key={}, messageId={}, correlationId={}",
            TopicNames.COMMANDS_TOPIC,
            accountId,
            command.metadata().messageId(),
            command.metadata().correlationId(),
            error
        );
        return;
      }

      log.info(
          "Command published. topic={}, partition={}, offset={}, key={}, messageId={}, correlationId={}",
          result.getRecordMetadata().topic(),
          result.getRecordMetadata().partition(),
          result.getRecordMetadata().offset(),
          accountId,
          command.metadata().messageId(),
          command.metadata().correlationId()
      );
    });

    return future;
  }
}
