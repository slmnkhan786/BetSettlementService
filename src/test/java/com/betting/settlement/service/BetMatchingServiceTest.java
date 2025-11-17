package com.betting.settlement.service;


import com.betting.settlement.model.Bet;
import com.betting.settlement.repository.BetRepository;
import com.betting.settlement.request.EventOutcomeRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BetMatchingServiceTest {

    @Mock
    private BetRepository betRepository;

    @InjectMocks
    private BetMatchingService betMatchingService;

    private EventOutcomeRequest outcomeRequest;

    @BeforeEach
    void setUp() {
        outcomeRequest = new EventOutcomeRequest();
        outcomeRequest.setEventId("E101");
    }

    @Test
    void testFindBetsToSettle_Success() {
        Bet bet = Bet.builder()
                .betId("E101")
                .build();

        when(betRepository.findByEventId("E101")).thenReturn(List.of(bet));

        List<Bet> bets = betMatchingService.findBetsToSettle(outcomeRequest);

        assertFalse(bets.isEmpty());
        assertEquals(1, bets.size());
        verify(betRepository, times(1)).findByEventId("E101");
    }

    @Test
    void testFindBetsToSettle_NoBetsFound() {
        when(betRepository.findByEventId("E101")).thenReturn(List.of());

        List<Bet> bets = betMatchingService.findBetsToSettle(outcomeRequest);

        assertTrue(bets.isEmpty());
        verify(betRepository, times(1)).findByEventId("E101");
    }

    @Test
    void testFindBetsToSettle_NullEventId() {
        outcomeRequest.setEventId(null);

        List<Bet> bets = betMatchingService.findBetsToSettle(outcomeRequest);

        assertTrue(bets.isEmpty());
        verifyNoInteractions(betRepository);
    }
}
