package com.cashbank.atm.processor.config;

import com.cashbank.atm.common.messaging.Command;
import com.cashbank.atm.common.messaging.MessageEnvelope;
import com.cashbank.atm.common.messaging.TopicNames;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.Map;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaListenerConfig {

  @Bean
  public ConsumerFactory<String, MessageEnvelope<Command>> commandConsumerFactory(KafkaProperties kafkaProperties) {
    Map<String, Object> props = kafkaProperties.buildConsumerProperties(null);

    JsonDeserializer<MessageEnvelope<Command>> valueDeserializer =
        new JsonDeserializer<>(new TypeReference<>() {
        });

    valueDeserializer.addTrustedPackages("com.cashbank.atm.common");
    valueDeserializer.setUseTypeHeaders(false);

    return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), valueDeserializer);
  }

  @Bean
  public ConcurrentKafkaListenerContainerFactory<String, MessageEnvelope<Command>> commandKafkaListenerContainerFactory(
      ConsumerFactory<String, MessageEnvelope<Command>> commandConsumerFactory,
      DefaultErrorHandler commandErrorHandler
  ) {
    ConcurrentKafkaListenerContainerFactory<String, MessageEnvelope<Command>> factory =
        new ConcurrentKafkaListenerContainerFactory<>();

    factory.setConsumerFactory(commandConsumerFactory);
    factory.setCommonErrorHandler(commandErrorHandler);
    return factory;
  }

  @Bean
  public DefaultErrorHandler commandErrorHandler(KafkaTemplate<String, Object> kafkaTemplate) {
    DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
        kafkaTemplate,
        (record, ex) -> new TopicPartition(TopicNames.COMMANDS_TOPIC + ".dlt", record.partition())
    );

    FixedBackOff backOff = new FixedBackOff(1_000L, 3L);
    return new DefaultErrorHandler(recoverer, backOff);
  }
}

