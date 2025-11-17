package com.betting.settlement.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BetPlacementRequest {

    @NotBlank(message = "betId is required")
    private String betId;

    @NotBlank(message = "eventId is required")
    private String eventId;

    @NotBlank(message = "userId is required")
    private String userId;

    @Min(value = 1, message = "amount must be greater than 0")
    private double amount;

    @NotBlank(message = "eventWinnerId is required")
    private String eventWinnerId;

    private String eventMarketId;
}

