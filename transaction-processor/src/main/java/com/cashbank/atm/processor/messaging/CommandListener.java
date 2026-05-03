package com.cashbank.atm.processor.messaging;

import com.cashbank.atm.common.messaging.Command;
import com.cashbank.atm.common.messaging.MessageEnvelope;
import com.cashbank.atm.common.messaging.TopicNames;
import com.cashbank.atm.processor.service.CommandProcessingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CommandListener {

  private final CommandProcessingService commandProcessingService;

  public CommandListener(CommandProcessingService commandProcessingService) {
    this.commandProcessingService = commandProcessingService;
  }

  @KafkaListener(
      topics = TopicNames.COMMANDS_TOPIC,
      containerFactory = "commandKafkaListenerContainerFactory"
  )
  public void onMessage(MessageEnvelope<Command> command) {
    commandProcessingService.process(command);
  }
}

