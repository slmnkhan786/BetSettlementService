package com.betting.settlement.service;

import com.betting.settlement.exception.EntityNotFoundException;
import com.betting.settlement.model.Bet;
import com.betting.settlement.repository.BetRepository;
import com.betting.settlement.request.BetPlacementRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;


@Service
public class BetPlacementService {

    private final BetRepository betRepository;

    public BetPlacementService(BetRepository betRepository) {
        this.betRepository = betRepository;
    }

    public Bet createBet(@Valid BetPlacementRequest request) {
        Bet bet = Bet.builder()
                .betId(request.getBetId())
                .eventId(request.getEventId())
                .amount(request.getAmount())
                .userId(request.getUserId())
                .eventMarketId(request.getEventMarketId())
                .eventWinnerId(request.getEventWinnerId())
                .settled(Boolean.FALSE)
                .build();


        // Save only if not exists (atomic)
        return betRepository.saveIfNotExists(bet);
    }

    public Bet getBetById(String betId) {
        return betRepository.findById(betId)
                .orElseThrow(() -> new EntityNotFoundException("Bet not found: " + betId));
    }
}

