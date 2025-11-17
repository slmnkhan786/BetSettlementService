package com.betting.settlement.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class Bet {
    private String betId;
    private String eventId;
    private String userId;
    private String eventMarketId;
    private String eventWinnerId;
    private Double amount;
    private boolean settled;
    private boolean won;
}



