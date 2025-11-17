package com.betting.settlement.producer;

import com.betting.settlement.exception.MessagePublishException;
import org.springframework.kafka.core.KafkaTemplate;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
public class KafkaMessageProducer<T> implements MessageProducer<T> {

    private final KafkaTemplate<String, T> kafkaTemplate;

    public KafkaMessageProducer(KafkaTemplate<String, T> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void sendMessage(String topic, T message) {
        CompletableFuture<SendResult<String, T>> future =
                kafkaTemplate.send(topic, message);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Kafka sent event outcome: event = {} topic={} partition={} offset={}",
                        message,
                        topic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()
                );
            } else {
                throw new MessagePublishException("Failed to send message to Kafka topic: " + topic, ex);
            }
        });
    }
}



