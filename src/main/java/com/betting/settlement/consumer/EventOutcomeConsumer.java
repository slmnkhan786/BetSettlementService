package com.betting.settlement.consumer;

import com.betting.settlement.request.EventOutcomeRequest;
import com.betting.settlement.model.Bet;
import com.betting.settlement.model.SettlementMessage;
import com.betting.settlement.producer.MessageProducer;
import com.betting.settlement.service.BetMatchingService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Slf4j
@Component
@Validated
public class EventOutcomeConsumer {

    private final BetMatchingService betMatchingService;
    private final MessageProducer<SettlementMessage> settlementProducer;
    private final String settlementTopic;

    public EventOutcomeConsumer(BetMatchingService betMatchingService,
                                @Qualifier("rocketMQMessageProducer") MessageProducer<SettlementMessage> settlementProducer,
                                @Value("${rocketmq.settlement.topic}") String settlementTopic) {
        this.betMatchingService = betMatchingService;
        this.settlementProducer = settlementProducer;
        this.settlementTopic = settlementTopic;
    }

    @KafkaListener(topics = "${kafka.topic.event-outcomes}", groupId = "${kafka.consumer.groupId}")
    public void consume(@Valid EventOutcomeRequest outcome) {
        log.info("Kafka received event outcome: {}", outcome);

        if (outcome == null || outcome.getEventId() == null) {
            log.warn("Ignoring invalid outcome: {}", outcome);
            return;
        }

        List<Bet> betsToSettle = betMatchingService.findBetsToSettle(outcome);

        if (CollectionUtils.isEmpty(betsToSettle)) {
            log.info("No bets to settle for eventId={}", outcome.getEventId());
            return;
        }

        for (Bet bet : betsToSettle) {
            SettlementMessage msg = SettlementMessage.builder()
                    .betId(bet.getBetId())
                    .eventWinnerId(outcome.getEventWinnerId())
                    .build();

            try {
                settlementProducer.sendMessage(settlementTopic, msg);
            } catch (Exception ex) {
                log.error("Failed to send settlement for betId={}", bet.getBetId(), ex);
            }
        }
    }
}


