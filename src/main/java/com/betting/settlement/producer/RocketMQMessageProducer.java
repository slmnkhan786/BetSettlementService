package com.betting.settlement.producer;

import com.betting.settlement.exception.MessagePublishException;
import com.betting.settlement.model.SettlementMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

@Component("rocketMQMessageProducer")
@Slf4j
public class RocketMQMessageProducer implements MessageProducer<SettlementMessage> {

    private final RocketMQTemplate rocketMQTemplate;

    public RocketMQMessageProducer(RocketMQTemplate rocketMQTemplate) {
        this.rocketMQTemplate = rocketMQTemplate;
    }

    @Override
    public void sendMessage(String topic, SettlementMessage message) {
        try {
            rocketMQTemplate.convertAndSend(topic, message);
            log.info("Bet Settlement event Sent: " + message);
        } catch (Exception ex) {
            throw new MessagePublishException("Failed to send Bet Settlement event", ex);
        }
    }
}

