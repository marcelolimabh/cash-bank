package com.cashbank.atm.projection.messaging;

import com.cashbank.atm.common.messaging.Event;
import com.cashbank.atm.common.messaging.MessageEnvelope;
import com.cashbank.atm.common.messaging.TopicNames;
import com.cashbank.atm.projection.service.EventProjectionService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EventListener {

  private final EventProjectionService eventProjectionService;

  public EventListener(EventProjectionService eventProjectionService) {
    this.eventProjectionService = eventProjectionService;
  }

  @KafkaListener(
      topics = TopicNames.EVENTS_TOPIC,
      containerFactory = "eventKafkaListenerContainerFactory"
  )
  public void onMessage(MessageEnvelope<Event> event) {
    eventProjectionService.project(event);
  }
}

