package com.betting.settlement.repository;

import com.betting.settlement.model.Bet;
import com.betting.settlement.model.SettlementMessage;
import com.betting.settlement.service.betsettlement.BetSettlementStrategy;

import java.util.*;

public interface BetRepository {
    Optional<Bet> findById(String betId);

    Bet saveIfNotExists(Bet bet);

    List<Bet> findByEventId(String eventId);

    Optional<Bet> updateForSettlement(SettlementMessage msg,
                                      BetSettlementStrategy<Bet, SettlementMessage> strategy);
}
