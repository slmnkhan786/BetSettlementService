package com.betting.settlement.service.betsettlement;


import com.betting.settlement.enums.BetType;
import com.betting.settlement.exception.EntityNotFoundException;
import com.betting.settlement.model.Bet;
import com.betting.settlement.model.SettlementMessage;
import com.betting.settlement.repository.BetRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;


@Service
@Validated
@Slf4j
public class BetSettlementService {
    private final BetRepository betRepository;

    private final BetSettlementStrategyFactory strategyFactory;

    public BetSettlementService(BetRepository betRepository, BetSettlementStrategyFactory strategyFactory) {
        this.betRepository = betRepository;
        this.strategyFactory = strategyFactory;
    }


    public Bet settleBet(SettlementMessage msg) {
        BetSettlementStrategy<Bet, SettlementMessage> strategy =
                (BetSettlementStrategy<Bet, SettlementMessage>)
                        strategyFactory.getStrategy(BetType.STANDARD.name());

        return betRepository.updateForSettlement(msg, strategy)
                .orElseThrow(() -> new EntityNotFoundException("Bet not found: " + msg.getBetId()));
    }

}



