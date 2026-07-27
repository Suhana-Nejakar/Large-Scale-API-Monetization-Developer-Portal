package com.acme.apimonetization.usage;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component @RequiredArgsConstructor @ConditionalOnProperty(name="app.usage.kafka-enabled",havingValue="true",matchIfMissing=true)
public class UsageConsumer {
 private final UsageService service;
 @KafkaListener(topics="${app.usage-topic:api-usage-events}") public void consume(UsageDtos.Request event){service.persist(event);}
}
