package com.betting.settlement.controller;

import com.betting.settlement.request.EventOutcomeRequest;
import com.betting.settlement.producer.KafkaMessageProducer;
import com.betting.settlement.response.ApiResponse;
import com.betting.settlement.response.ResponseFactory;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/event-outcomes")
public class EventOutcomeController {

    private final KafkaMessageProducer kafkaProducer;
    private final ResponseFactory responseFactory;

    @Value("${kafka.topic.event-outcomes}")
    private String eventOutcomesTopic;

    public EventOutcomeController(KafkaMessageProducer kafkaProducer, ResponseFactory responseFactory) {
        this.kafkaProducer = kafkaProducer;
        this.responseFactory = responseFactory;
    }

    /**
     * Publish a sports event outcome to Kafka.
     */
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<String>> publishEventOutcome(@Valid @RequestBody EventOutcomeRequest eventOutcome) {

        kafkaProducer.sendMessage(eventOutcomesTopic, eventOutcome);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseFactory.success("Event outcome published successfully to Kafka.", "eventId: "
                        + eventOutcome.getEventId(), HttpStatus.OK));
    }
}
