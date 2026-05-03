package com.cashbank.atm.common.messaging;

/**
 * Centralized Kafka topic names used across the applications.
 *
 * <p>Keeping topic names in a shared module reduces the chance of typos and makes it easier to
 * rename topics consistently across producers and consumers.</p>
 */
public final class TopicNames {

  public static final String COMMANDS_TOPIC = "atm.commands.v1";
  public static final String EVENTS_TOPIC = "atm.events.v1";

  private TopicNames() {
  }
}
