package com.betting.settlement.service.betsettlement;

public interface BetSettlementStrategy<U, V> {

    /**
     * Whether this strategy supports handling this specific betType.
     */
    boolean supports(String betType);

    /**
     * Applies settlement logic.
     * @param bet domain object to settle
     * @param settlementData settlement input (message, outcome, etc.)
     * @return updated U (settled bet)
     */
    U settle(U bet, V settlementData);
}

