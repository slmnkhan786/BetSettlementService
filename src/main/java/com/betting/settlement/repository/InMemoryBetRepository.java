package com.betting.settlement.repository;

import com.betting.settlement.exception.DuplicateBetException;
import com.betting.settlement.model.Bet;
import com.betting.settlement.model.SettlementMessage;
import com.betting.settlement.service.betsettlement.BetSettlementStrategy;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

@Slf4j
@Repository
@Primary
public class InMemoryBetRepository implements BetRepository {

    private final ConcurrentMap<String, Bet> betStore = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void loadInitialData() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("bets.json")) {
            if (is != null) {
                List<Bet> bets = objectMapper.readValue(is, new TypeReference<List<Bet>>() {
                });
                bets.forEach(b -> betStore.put(b.getBetId(), b));
                log.info("Loaded {} bets into memory", bets.size());
            }
        } catch (Exception e) {
            log.error("Failed loading bets.json", e);
        }
    }

    @Override
    public Optional<Bet> findById(String betId) {
        Bet bet = betStore.get(betId);

        // return a defensive copy
        return bet == null ? Optional.empty()
                : Optional.of(bet.toBuilder().build());
    }

    @Override
    public Bet saveIfNotExists(Bet bet) {

        Bet newBet = betStore.putIfAbsent(bet.getBetId(), bet);

        if (newBet != null) {
            throw new DuplicateBetException("Bet already exists: " + bet.getBetId());
        }

        return bet;
    }

    @Override
    public List<Bet> findByEventId(String eventId) {
        return betStore.values().stream()
                .filter(b -> b.getEventId().equals(eventId) && !b.isSettled())
                .map(b -> b.toBuilder().build()) // defensive copy
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Bet> updateForSettlement(SettlementMessage msg,
                                             BetSettlementStrategy<Bet, SettlementMessage> strategy) {

        return Optional.ofNullable(
                betStore.computeIfPresent(msg.getBetId(), (id, bet) -> {

                    if (Boolean.TRUE.equals(bet.isSettled()))
                        return bet; // idempotent

                    return strategy.settle(bet, msg);
                })
        );
    }
}

