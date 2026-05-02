package com.example.dinereservepaymentservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
  @Bean
  public NewTopic paymentEventsTopic() {
    return TopicBuilder.name("payment-events-topic").partitions(1).replicas(1).build();
  }
}
