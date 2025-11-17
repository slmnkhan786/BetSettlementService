package com.betting.settlement.consumer;

import com.betting.settlement.exception.EntityNotFoundException;
import com.betting.settlement.model.Bet;
import com.betting.settlement.model.SettlementMessage;
import com.betting.settlement.service.betsettlement.BetSettlementService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(topic = "${rocketmq.settlement.topic}", consumerGroup = "bet-settlement-consumer")
public class BetSettlementConsumer implements RocketMQListener<SettlementMessage> {

    private final BetSettlementService settlementService;

    public BetSettlementConsumer(BetSettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @Override
    public void onMessage(SettlementMessage message) {
        log.info("Received settlement message: {}", message);
        try {
            Bet bet = settlementService.settleBet(message);
            log.info("Bet settled successfully: {}", bet);
        } catch (EntityNotFoundException ex) {
            log.warn("Bet not found for settlement message: {}", message.getBetId());
        } catch (Exception ex) {
            log.error("Unexpected error while settling bet: {}", message.getBetId(), ex);
            throw ex;
        }
    }
}
