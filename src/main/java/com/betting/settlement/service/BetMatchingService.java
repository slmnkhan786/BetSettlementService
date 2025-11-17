package com.betting.settlement.service;

import com.betting.settlement.model.Bet;
import com.betting.settlement.request.EventOutcomeRequest;
import com.betting.settlement.repository.BetRepository;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
@Slf4j
public class BetMatchingService {

    private final BetRepository betRepository;

    public BetMatchingService(BetRepository betRepository) {
        this.betRepository = betRepository;
    }

    public List<Bet> findBetsToSettle(@NotNull EventOutcomeRequest outcome) {

        if (outcome.getEventId() == null) {
            log.warn("EventOutcome has null eventId, returning empty list");
            return List.of();
        }

        List<Bet> eventBets = betRepository.findByEventId(outcome.getEventId());

        if (eventBets.isEmpty()) {
            log.debug("No bets found for eventId={}", outcome.getEventId());
            return List.of();
        }

        return eventBets;
    }

}
