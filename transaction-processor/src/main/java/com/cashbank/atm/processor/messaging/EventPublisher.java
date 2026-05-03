package com.cashbank.atm.processor.messaging;

import com.cashbank.atm.common.messaging.Event;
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
public class EventPublisher {

  private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);

  private final KafkaTemplate<String, Object> kafkaTemplate;

  public EventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  public CompletableFuture<SendResult<String, Object>> publish(UUID accountId, MessageEnvelope<Event> event) {
    ProducerRecord<String, Object> record = new ProducerRecord<>(
        TopicNames.EVENTS_TOPIC,
        accountId.toString(),
        event
    );

    record.headers().add("messageId", event.metadata().messageId().toString().getBytes(StandardCharsets.UTF_8));
    record.headers().add("correlationId", event.metadata().correlationId().toString().getBytes(StandardCharsets.UTF_8));

    if (event.metadata().causationId() != null) {
      record.headers().add("causationId", event.metadata().causationId().toString().getBytes(StandardCharsets.UTF_8));
    }

    CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(record);

    future.whenComplete((result, error) -> {
      if (error != null) {
        log.error(
            "Failed to publish event. topic={}, key={}, messageId={}, correlationId={}",
            TopicNames.EVENTS_TOPIC,
            accountId,
            event.metadata().messageId(),
            event.metadata().correlationId(),
            error
        );
        return;
      }

      log.info(
          "Event published. topic={}, partition={}, offset={}, key={}, messageId={}, correlationId={}",
          result.getRecordMetadata().topic(),
          result.getRecordMetadata().partition(),
          result.getRecordMetadata().offset(),
          accountId,
          event.metadata().messageId(),
          event.metadata().correlationId()
      );
    });

    return future;
  }
}

