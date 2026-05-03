package com.cashbank.atm.processor.config;

import com.cashbank.atm.common.messaging.TopicNames;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

  @Bean
  public NewTopic commandsTopic() {
    return TopicBuilder.name(TopicNames.COMMANDS_TOPIC)
        .partitions(3)
        .replicas(1)
        .build();
  }

  @Bean
  public NewTopic commandsDltTopic() {
    return TopicBuilder.name(TopicNames.COMMANDS_TOPIC + ".dlt")
        .partitions(3)
        .replicas(1)
        .build();
  }

  @Bean
  public NewTopic eventsTopic() {
    return TopicBuilder.name(TopicNames.EVENTS_TOPIC)
        .partitions(3)
        .replicas(1)
        .build();
  }
}

