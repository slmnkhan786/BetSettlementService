package com.betting.settlement.service;

import com.betting.settlement.exception.EntityNotFoundException;
import com.betting.settlement.model.Bet;
import com.betting.settlement.model.SettlementMessage;
import com.betting.settlement.repository.BetRepository;
import com.betting.settlement.service.betsettlement.BetSettlementService;
import com.betting.settlement.service.betsettlement.BetSettlementStrategy;
import com.betting.settlement.service.betsettlement.BetSettlementStrategyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BetSettlementServiceTest {

    @Mock
    private BetRepository betRepository;

    @Mock
    private BetSettlementStrategyFactory strategyFactory;

    @Mock
    private BetSettlementStrategy<Bet, SettlementMessage> strategy;

    @InjectMocks
    private BetSettlementService betSettlementService;

    private SettlementMessage settlementMessage;

    @BeforeEach
    void setUp() {
        settlementMessage = new SettlementMessage();
        settlementMessage.setBetId("B001");
        when(strategyFactory.getStrategy(anyString()))
                .thenReturn((BetSettlementStrategy) strategy);
    }


    @Test
    void testSettleBet_Success() {
        Bet bet = Bet.builder()
                .betId("B001")
                .build();

        when(betRepository.updateForSettlement(settlementMessage, strategy)).thenReturn(Optional.of(bet));

        Bet settledBet = betSettlementService.settleBet(settlementMessage);

        assertNotNull(settledBet);
        assertEquals("B001", settledBet.getBetId());
        verify(betRepository, times(1)).updateForSettlement(settlementMessage, strategy);
    }

    @Test
    void testSettleBet_BetNotFound() {
        when(betRepository.updateForSettlement(settlementMessage, strategy)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> betSettlementService.settleBet(settlementMessage));

        assertEquals("Bet not found: B001", exception.getMessage());
        verify(betRepository, times(1)).updateForSettlement(settlementMessage, strategy);
    }
}
