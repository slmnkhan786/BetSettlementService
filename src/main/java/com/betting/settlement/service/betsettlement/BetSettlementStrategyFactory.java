package com.betting.settlement.service.betsettlement;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BetSettlementStrategyFactory {

    private final List<BetSettlementStrategy<?, ?>> strategies;

    public BetSettlementStrategyFactory(List<BetSettlementStrategy<?, ?>> strategies) {
        this.strategies = strategies;
    }

    public BetSettlementStrategy<?, ?> getStrategy(String betType) {
        return strategies.stream()
                .filter(s -> s.supports(betType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported betType: " + betType));
    }
}

