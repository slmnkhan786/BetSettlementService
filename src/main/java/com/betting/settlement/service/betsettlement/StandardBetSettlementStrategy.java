package com.betting.settlement.service.betsettlement;

import com.betting.settlement.enums.BetType;
import com.betting.settlement.model.Bet;
import com.betting.settlement.model.SettlementMessage;
import org.springframework.stereotype.Service;

@Service
public class StandardBetSettlementStrategy implements BetSettlementStrategy<Bet, SettlementMessage> {

    @Override
    public boolean supports(String betType) {
        return BetType.STANDARD.name().equalsIgnoreCase(betType);
    }

    @Override
    public Bet settle(Bet bet, SettlementMessage msg) {
        bet.setSettled(true);
        bet.setWon(msg.getEventWinnerId().equals(bet.getEventWinnerId()));
        return bet;
    }
}

